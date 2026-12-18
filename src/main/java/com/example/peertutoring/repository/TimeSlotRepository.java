package com.example.peertutoring.repository;

import com.example.peertutoring.domain.TimeSlot;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    /**
     * Row-level lock (SELECT ... FOR UPDATE) on the slot. Every decision on a request for this slot
     * takes this lock first, so two concurrent "accept" calls are serialized and the loser sees the
     * winner's CONFIRMED row.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from TimeSlot s where s.id = :id")
    Optional<TimeSlot> findByIdForUpdate(@Param("id") Long id);
}
