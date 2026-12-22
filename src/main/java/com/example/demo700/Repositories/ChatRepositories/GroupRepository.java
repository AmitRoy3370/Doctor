package com.example.demo700.Repositories.ChatRepositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.demo700.Model.ChatModels.Group;

@Repository
public interface GroupRepository extends JpaRepository<Group, String> {

    // Find all groups whose `members` list contains the given user id
    @Query(value = "SELECT * FROM \"group\" WHERE :userId = ANY(members)", nativeQuery = true)
    List<Group> findByMembersContaining(String userId);

    // Find groups by (partial, case-insensitive) name
    List<Group> findByGroupNameContainingIgnoreCase(String groupName);

    // Find groups created by a specific user
    List<Group> findByCreatedBy(String creatorId);
}
