package com.learning.air_bnb.Services.impl;

import com.learning.air_bnb.Advice.Exceptions.ResourceNotFoundException;
import com.learning.air_bnb.Advice.Exceptions.UnAuthorizedException;
import com.learning.air_bnb.DTOs.HotelDTO;
import com.learning.air_bnb.DTOs.HotelInfoDTO;
import com.learning.air_bnb.DTOs.RoomDTO;
import com.learning.air_bnb.Entities.Hotel;
import com.learning.air_bnb.Entities.Room;
import com.learning.air_bnb.Entities.User;
import com.learning.air_bnb.Repositories.HotelRepository;
import com.learning.air_bnb.Repositories.RoomRepository;
import com.learning.air_bnb.Services.HotelService;
import com.learning.air_bnb.Services.InventoryService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@Slf4j
@RequiredArgsConstructor
public class HotelServiceImpl implements HotelService {

    private  final HotelRepository hotelRepository;
    private final InventoryService inventoryService;
    private final ModelMapper modelMapper;
    private final RoomRepository roomRepository;

    @Override
    public HotelDTO createNewHotel(HotelDTO hotel) {
        Hotel newHotel=modelMapper.map(hotel,Hotel.class);
        newHotel.setActive(false);
        User user=(User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        newHotel.setOwner(user);
        hotelRepository.save(newHotel);
        return modelMapper.map(newHotel,HotelDTO.class);
    }

    @Override
    public HotelDTO getHotelById(Long hotelId) {
        Hotel hotel=hotelRepository.findById(hotelId)
                .orElseThrow( ()->new ResourceNotFoundException("Hotel Not Found with id: "+hotelId));
        User user=(User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(!user.equals(hotel.getOwner())){
            throw new UnAuthorizedException("Current user is not owner of Hotel with id: "+hotelId);
        }
        return modelMapper.map(hotel,HotelDTO.class);
    }

    @Override
    public List<HotelDTO> getAllHotels() {
        List<Hotel> hotels=hotelRepository.findAll();
        return hotels.stream()
                .map(hotel->modelMapper.map(hotel,HotelDTO.class))
                .toList();
    }

    @Override
    public HotelDTO updateHotelById(Long hotelId, HotelDTO hotelDTO) {
        Hotel oldHotel=hotelRepository.findById(hotelId)
                .orElseThrow(()->new ResourceNotFoundException("Hotel Not Found with id: "+hotelId));


        User user=(User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(!user.equals(oldHotel.getOwner())){
            throw new UnAuthorizedException("Current user is not owner of Hotel with id: "+hotelId);
        }
        modelMapper.map(hotelDTO,oldHotel);
        oldHotel.setHotelId(hotelId);
        hotelRepository.save(oldHotel);
        return modelMapper.map(oldHotel,HotelDTO.class);
    }

    @Override
    @Transactional
    public void deleteHotelById(Long hotelId) {

            Hotel hotel=hotelRepository.findById(hotelId)
                    .orElseThrow( ()->new ResourceNotFoundException("Hotel Not Found with id: "+hotelId));

            for(Room room:hotel.getRooms()){
                inventoryService.deleteAllInventories(room);
                roomRepository.deleteById(room.getRoomId());
            }
            hotelRepository.deleteById(hotelId);
    }

    @Override
    @Transactional
    public void activateHotelById(Long hotelId) {
        Hotel hotel=hotelRepository.findById(hotelId)
                .orElseThrow( ()->new ResourceNotFoundException("Hotel Not Found with id: "+hotelId));

        User user=(User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if(!user.equals(hotel.getOwner())){
            throw new UnAuthorizedException("Current user is not owner of Hotel with id: "+hotelId);
        }


        if(!hotel.getActive()){
            hotel.setActive(true);
            hotelRepository.save(hotel);
        }else{
            throw new IllegalStateException("Hotel is already active");
        }


        for(Room room:hotel.getRooms()){
            inventoryService.initializeRoomForYEAR(room);
        }
    }

    @Override
    public HotelInfoDTO getHotelInfoById(Long hotelId) {
        Hotel hotel=hotelRepository.findById(hotelId).orElseThrow(
                ()->new ResourceNotFoundException("Hotel Not Found with id: "+hotelId)
        );
        List<RoomDTO> rooms=hotel.getRooms()
                .stream()
                .map(room->modelMapper.map(room,RoomDTO.class))
                .toList();
        HotelDTO hotelDTO=modelMapper.map(hotel,HotelDTO.class);

       return new HotelInfoDTO(hotelDTO,rooms);
    }


}
