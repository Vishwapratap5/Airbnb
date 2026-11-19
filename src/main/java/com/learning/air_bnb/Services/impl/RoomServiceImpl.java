package com.learning.air_bnb.Services.impl;

import com.learning.air_bnb.Advice.Exceptions.ResourceNotFoundException;
import com.learning.air_bnb.Advice.Exceptions.UnAuthorizedException;
import com.learning.air_bnb.DTOs.RoomDTO;
import com.learning.air_bnb.Entities.Enums.Role;
import com.learning.air_bnb.Entities.Hotel;
import com.learning.air_bnb.Entities.Room;
import com.learning.air_bnb.Entities.User;
import com.learning.air_bnb.Repositories.HotelRepository;
import com.learning.air_bnb.Repositories.RoomRepository;
import com.learning.air_bnb.Services.CurrentUserService;
import com.learning.air_bnb.Services.InventoryService;
import com.learning.air_bnb.Services.RoomService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final ModelMapper modelMapper;
    private final InventoryService inventoryService;
    private final CurrentUserService currentUserService;

    @Override
    public RoomDTO createNewRoom(Long hotelId, RoomDTO roomDTO) {

        Hotel hotel = hotelRepository.findById(hotelId).
                orElseThrow(
                        () -> new ResourceNotFoundException("Hotel with id " + hotelId + " not found")
                );

        User user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (!user.equals(hotel.getOwner())) {
            throw new UnAuthorizedException("Current user is not owner of Hotel with id: " + hotelId);
        }
        Room room = modelMapper.map(roomDTO, Room.class);
        room.setHotel(hotel);
        roomRepository.save(room);

        if (hotel.getActive()) {
            inventoryService.initializeRoomForYEAR(room);
        }
        return modelMapper.map(room, RoomDTO.class);
    }

    @Override
    public RoomDTO getHotelRoomById(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room with id " + roomId + " not found"));
        return modelMapper.map(room, RoomDTO.class);
    }

    @Override
    public List<RoomDTO> getAllHotelRooms(Long hotelId) {

        Hotel hotel = hotelRepository.findById(hotelId).
                orElseThrow(
                        () -> new ResourceNotFoundException("Hotel with id " + hotelId + " not found")
                );
        User user=(User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(!user.equals(hotel.getOwner())){
            throw new UnAuthorizedException("Current user is not owner of Hotel with id: "+hotelId);
        }
        return hotel.getRooms().stream()
                .map(r -> modelMapper.map(r, RoomDTO.class))
                .toList();
    }

    @Override
    @Transactional
    public void deleteHotelRoomById(Long roomId) {

        Room room = roomRepository.findById(roomId).
                orElseThrow(() -> new ResourceNotFoundException("Room with id " + roomId + " not found"));
        User user=(User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(!user.equals(room.getHotel().getOwner())){
            throw new UnAuthorizedException("Current user is not owner of room with id : "+room.getRoomId());
        }
        inventoryService.deleteAllInventories(room);
        roomRepository.deleteById(roomId);
    }

    @Override
    @Transactional
    public RoomDTO updateRoomById(Long hotelId, Long roomId, RoomDTO roomDTO) {
        Hotel hotel=hotelRepository.findByHotelId(hotelId).orElseThrow(()-> new ResourceNotFoundException("Hotel with id " + hotelId + " not found"));
        User user=currentUserService.getCurrentUser();

        if(!hotel.getOwner().equals(user)){
            throw new UnAuthorizedException("Current user is not owner of Hotel");
        }

        Room room=roomRepository.findByRoomId(roomId).orElseThrow(()->new ResourceNotFoundException("Room with id: "+roomId+"not found.."));
        modelMapper.map(roomDTO, room);
        room.setRoomId(roomId);

        //TODO: If price is updated then update the inventory for this room
       Room updatedRoom= roomRepository.save(room);
        return modelMapper.map(updatedRoom, RoomDTO.class);
    }
}
