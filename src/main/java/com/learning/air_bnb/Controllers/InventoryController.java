package com.learning.air_bnb.Controllers;

import com.learning.air_bnb.DTOs.InventoryDTO;
import com.learning.air_bnb.DTOs.UpdateInventoryRequestDTO;
import com.learning.air_bnb.Services.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/rooms/{roomId}")
    public ResponseEntity<List<InventoryDTO>> getAllInventoryByRoomId(@PathVariable("roomId") Long roomId){

        return ResponseEntity.ok(inventoryService.getAllInventoryByRoomId(roomId));
    }

    @PatchMapping("rooms/{roomId}")
    public ResponseEntity<Void> updateInventory(@RequestBody UpdateInventoryRequestDTO updateInventoryRequestDTO, @PathVariable("roomId") Long roomId){
        inventoryService.updateInventory(roomId,updateInventoryRequestDTO);
        return ResponseEntity.noContent().build();
    }
}
