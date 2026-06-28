package com.subjectprojection.library.controller;

import com.subjectprojection.library.dto.RoomDtos;
import com.subjectprojection.library.service.RoomService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RoomController {
    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping("/rooms")
    public Map<String, List<RoomDtos.RoomView>> rooms() {
        return Map.of("rooms", roomService.listRooms());
    }
}
