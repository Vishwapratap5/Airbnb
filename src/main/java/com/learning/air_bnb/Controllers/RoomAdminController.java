package com.learning.air_bnb.Controllers;

import com.learning.air_bnb.DTOs.RoomDTO;
import com.learning.air_bnb.Entities.Room;
import com.learning.air_bnb.Services.RoomService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/hotels/{hotelId}/rooms")
@AllArgsConstructor
public class RoomAdminController {

    private final RoomService roomService;

    @PostMapping
    public ResponseEntity<RoomDTO> addRoom(@PathVariable("hotelId") Long hotelId, @RequestBody RoomDTO room){
        RoomDTO roomDTO = roomService.createNewRoom(hotelId, room);
        return new ResponseEntity<>(roomDTO, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<RoomDTO>> getAllRooms(@PathVariable("hotelId") Long hotelId){
        List<RoomDTO> rooms=roomService.getAllHotelRooms(hotelId);
        return new ResponseEntity<>(rooms, HttpStatus.OK);
    }

    @GetMapping("/{roomId}")
    public ResponseEntity<RoomDTO>  getRoom(@PathVariable("hotelId") Long hotelId,@PathVariable("roomId") Long roomId){
        RoomDTO room=roomService.getHotelRoomById(roomId);
        return new ResponseEntity<>(room, HttpStatus.OK);
    }

    @DeleteMapping("/{roomId}")
    public ResponseEntity<RoomDTO> deleteRoom(@PathVariable("hotelId") Long hotelId,@PathVariable("roomId") Long roomId){
        roomService.deleteHotelRoomById(roomId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{roomId}/update")
    public ResponseEntity<RoomDTO> updateRoom(@PathVariable("hotelId") Long hotelId,
                                              @PathVariable("roomId")Long roomId,
                                              @RequestBody RoomDTO room){
        RoomDTO roomDTO = roomService.updateRoomById(hotelId,roomId, room);
        return new ResponseEntity<>(roomDTO, HttpStatus.CREATED);
    }
}
