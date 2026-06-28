package com.subjectprojection.library.service;

import com.subjectprojection.library.common.AuditActions;
import com.subjectprojection.library.common.IdGenerator;
import com.subjectprojection.library.common.JsonHelper;
import com.subjectprojection.library.dto.RoomDtos;
import com.subjectprojection.library.entity.Room;
import com.subjectprojection.library.enums.BookingStatus;
import com.subjectprojection.library.enums.RoomStatus;
import com.subjectprojection.library.exception.ApiException;
import com.subjectprojection.library.mapper.ViewMapper;
import com.subjectprojection.library.repository.BookingRepository;
import com.subjectprojection.library.repository.RoomRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class RoomService {
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final ViewMapper viewMapper;
    private final AuditService auditService;

    public RoomService(RoomRepository roomRepository, BookingRepository bookingRepository, ViewMapper viewMapper, AuditService auditService) {
        this.roomRepository = roomRepository;
        this.bookingRepository = bookingRepository;
        this.viewMapper = viewMapper;
        this.auditService = auditService;
    }

    public List<RoomDtos.RoomView> listRooms() {
        return roomRepository.findAll().stream().map(viewMapper::toRoom).toList();
    }

    public RoomDtos.RoomView create(String adminUserId, RoomDtos.CreateRoomRequest request) {
        Room room = new Room();
        room.setId(IdGenerator.create("room"));
        room.setName(request.name());
        room.setLocation(request.location());
        room.setCapacity(request.capacity());
        room.setEquipmentJson(JsonHelper.write(request.equipment() == null ? Set.of() : request.equipment()));
        room.setStatus(request.status() == null ? RoomStatus.available : request.status());
        room.setCreatedAt(Instant.now());
        room.setUpdatedAt(Instant.now());
        roomRepository.save(room);
        auditService.log(adminUserId, AuditActions.ROOM_CREATED, "room", room.getId(), Map.of("roomName", room.getName()));
        return viewMapper.toRoom(room);
    }

    public RoomDtos.RoomView update(String adminUserId, String roomId, RoomDtos.UpdateRoomRequest request) {
        Room room = roomRepository.findById(roomId).orElseThrow(() -> new ApiException(404, "Room not found."));
        if (request.name() != null) room.setName(request.name());
        if (request.location() != null) room.setLocation(request.location());
        if (request.capacity() != null) room.setCapacity(request.capacity());
        if (request.equipment() != null) room.setEquipmentJson(JsonHelper.write(request.equipment()));
        room.setUpdatedAt(Instant.now());
        roomRepository.save(room);
        auditService.log(adminUserId, AuditActions.ROOM_UPDATED, "room", roomId, Map.of());
        return viewMapper.toRoom(room);
    }

    public RoomDtos.RoomView updateStatus(String adminUserId, String roomId, RoomDtos.RoomStatusRequest request) {
        Room room = roomRepository.findById(roomId).orElseThrow(() -> new ApiException(404, "Room not found."));
        RoomStatus from = room.getStatus();
        room.setStatus(request.status());
        room.setUpdatedAt(Instant.now());
        roomRepository.save(room);
        auditService.log(adminUserId, AuditActions.ROOM_STATUS_CHANGED, "room", roomId, Map.of("fromStatus", from, "toStatus", request.status()));
        return viewMapper.toRoom(room);
    }

    public void delete(String adminUserId, String roomId) {
        Room room = roomRepository.findById(roomId).orElseThrow(() -> new ApiException(404, "Room not found."));
        boolean hasActive = bookingRepository.existsByRoomIdAndStatusIn(roomId, List.of(BookingStatus.pending, BookingStatus.approved));
        if (hasActive) throw new ApiException(409, "Room has active bookings and cannot be deleted.");
        roomRepository.delete(room);
        auditService.log(adminUserId, AuditActions.ROOM_DELETED, "room", roomId, Map.of("roomName", room.getName()));
    }
}
