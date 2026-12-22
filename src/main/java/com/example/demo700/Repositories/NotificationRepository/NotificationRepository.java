package com.example.demo700.Repositories.NotificationRepository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo700.Model.NotificationModel.Notification;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, String> {

    @Query("SELECT n FROM Notification n WHERE n.userId = :userId AND n.read = false")
    List<Notification> findByUserIdAndReadFalse(@Param("userId") String userId);

    @Query("SELECT n FROM Notification n WHERE n.userId = :userId")
    List<Notification> findByUserId(@Param("userId") String userId);
}