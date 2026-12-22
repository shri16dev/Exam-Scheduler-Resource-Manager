package com.srikar_dev.ExamSchedulerResourceManager.repository;
import com.srikar_dev.ExamSchedulerResourceManager.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface RoomRepository extends JpaRepository<Room, Long> {
 Optional<Room> findByRoomCodeIgnoreCase(String roomCode);
 List<Room> findByActiveTrueOrderByCapacityAscRoomCodeAsc();
}
