package com.example.demo.Services.UserServices;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class MFAServices {

	private static final Duration OTP_DURATION = Duration.ofMinutes(5);
	private SecureRandom secureRandom = new SecureRandom();
	@Autowired
	private StringRedisTemplate redis;
	private final int MAX_ATTEMPTS = 5;

	public record IssuedChallenge(String challengeId, String otp) {

	}

	public IssuedChallenge createChallenge(String userId, String channel) {

		String challengeId = UUID.randomUUID().toString();
		String key = key(challengeId);

		System.out.println("generated key:- " + key);

		String otp = String.format("%06d", secureRandom.nextInt(1_000_000));

		System.out.println("generated otp:- " + otp);

		String payload = userId + "|" + channel + "|" + sha256(otp) + "|0";

		System.out.println("payload:- " + payload);

		redis.opsForValue().set(key, payload, OTP_DURATION);

		System.out.println("returning challenge....");

		return new IssuedChallenge(challengeId, otp);

	}

	public String verifiedAndConsumes(String challengeId, String submittedOTP) {

		String key = key(challengeId);

		String payload = redis.opsForValue().get(key);

		String parts[] = payload.split("\\|", 4);

		String userId = parts[0];
		String channel = parts[1];
		String otp = parts[2];
		int attempt = Integer.parseInt(parts[3]);

		if (attempt >= MAX_ATTEMPTS) {

			throw new IllegalArgumentException("OTP token submitted attempt time expired...");

		}

		boolean matches = MessageDigest.isEqual(
        otp.getBytes(StandardCharsets.UTF_8),
        sha256(submittedOTP).getBytes(StandardCharsets.UTF_8));

		if (!matches) {

			Long remaining = redis.getExpire(key);

			Duration new_otp_duration = (remaining == null || remaining <= 0) ? OTP_DURATION
					: Duration.ofSeconds(remaining);

			String updatedPayload = userId + "|" + channel + "|" + sha256(otp) + "|" + (++attempt);

			redis.opsForValue().set(key, updatedPayload, new_otp_duration);

			throw new IllegalArgumentException("Invalid verification code");

		}

		redis.delete(key);

		return userId;

	}

	private String key(String key) {

		return "2fa:challenge:" + key;

	}

	private String sha256(String value) {

		try {

			MessageDigest digest = MessageDigest.getInstance("SHA-256");

			byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));

			return HexFormat.of().formatHex(hash);

		} catch (Exception e) {

			throw new IllegalArgumentException("Wrong digest Key...");

		}

	}

}
