package com.neusoft.education.groupbuy.controller;

import com.neusoft.education.groupbuy.entity.GroupBuyItem;
import com.neusoft.education.groupbuy.repository.GroupBuyItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/groupbuy")
@CrossOrigin(origins = "*")
public class GroupBuyController {
    
    @Autowired
    private GroupBuyItemRepository groupBuyItemRepository;
    
    /**
     * 获取所有团购商品（支持排序）
     */
    @GetMapping("/items")
    public ResponseEntity<Map<String, Object>> getAllItems(
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 确定排序方向
            Sort.Direction direction = sortDirection.equalsIgnoreCase("asc") ? 
                Sort.Direction.ASC : Sort.Direction.DESC;
            Sort sort = Sort.by(direction, sortBy);
            
            List<GroupBuyItem> items;
            
            // 根据筛选条件查询
            if (category != null && status != null) {
                GroupBuyItem.Category cat = GroupBuyItem.Category.valueOf(category.toUpperCase());
                GroupBuyItem.Status stat = GroupBuyItem.Status.valueOf(status.toUpperCase());
                items = groupBuyItemRepository.findByCategoryAndStatus(cat, stat);
            } else if (category != null) {
                GroupBuyItem.Category cat = GroupBuyItem.Category.valueOf(category.toUpperCase());
                items = groupBuyItemRepository.findByCategory(cat);
            } else if (status != null) {
                GroupBuyItem.Status stat = GroupBuyItem.Status.valueOf(status.toUpperCase());
                items = groupBuyItemRepository.findByStatus(stat);
            } else {
                items = groupBuyItemRepository.findAll(sort);
            }
            
            response.put("success", true);
            response.put("data", items);
            response.put("total", items.size());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取团购商品失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 根据ID获取团购商品
     */
    @GetMapping("/items/{id}")
    public ResponseEntity<Map<String, Object>> getItemById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        Optional<GroupBuyItem> item = groupBuyItemRepository.findById(id);
        if (item.isPresent()) {
            response.put("success", true);
            response.put("data", item.get());
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "团购商品不存在");
            return ResponseEntity.status(404).body(response);
        }
    }
    
    /**
     * 添加新的团购商品
     */
    @PostMapping("/items")
    public ResponseEntity<Map<String, Object>> addItem(@Valid @RequestBody GroupBuyItem item) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 验证价格合理性
            if (item.getGroupPrice().compareTo(item.getPrice()) >= 0) {
                response.put("success", false);
                response.put("message", "团购价必须低于原价");
                return ResponseEntity.status(400).body(response);
            }
            
            // 设置初始值
            item.setCreatedAt(LocalDateTime.now());
            item.setUpdatedAt(LocalDateTime.now());
            
            if (item.getStatus() == null) {
                item.setStatus(GroupBuyItem.Status.ACTIVE);
            }
            
            if (item.getCurrentQuantity() == null) {
                item.setCurrentQuantity(0);
            }
            
            GroupBuyItem savedItem = groupBuyItemRepository.save(item);
            response.put("success", true);
            response.put("data", savedItem);
            response.put("message", "团购商品添加成功");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            String errorMessage = "添加团购商品失败";
            if (e.getMessage().contains("分类")) {
                errorMessage = "请选择商品分类";
            } else if (e.getMessage().contains("名称")) {
                errorMessage = "请输入商品名称";
            } else if (e.getMessage().contains("价格")) {
                errorMessage = "请输入正确的价格";
            }
            response.put("success", false);
            response.put("message", errorMessage + ": " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 更新团购商品
     */
    @PutMapping("/items/{id}")
    public ResponseEntity<Map<String, Object>> updateItem(@PathVariable Long id, 
                                                         @Valid @RequestBody GroupBuyItem item) {
        Map<String, Object> response = new HashMap<>();
        
        Optional<GroupBuyItem> existingItem = groupBuyItemRepository.findById(id);
        if (!existingItem.isPresent()) {
            response.put("success", false);
            response.put("message", "团购商品不存在");
            return ResponseEntity.status(404).body(response);
        }
        
        try {
            // 验证价格合理性
            if (item.getGroupPrice().compareTo(item.getPrice()) >= 0) {
                response.put("success", false);
                response.put("message", "团购价必须低于原价");
                return ResponseEntity.status(400).body(response);
            }
            
            GroupBuyItem itemToUpdate = existingItem.get();
            
            // 更新字段
            itemToUpdate.setName(item.getName());
            itemToUpdate.setDescription(item.getDescription());
            itemToUpdate.setPrice(item.getPrice());
            itemToUpdate.setGroupPrice(item.getGroupPrice());
            itemToUpdate.setMinQuantity(item.getMinQuantity());
            itemToUpdate.setStockQuantity(item.getStockQuantity());
            itemToUpdate.setCategory(item.getCategory());
            itemToUpdate.setStatus(item.getStatus());
            itemToUpdate.setImageUrl(item.getImageUrl());
            itemToUpdate.setStartTime(item.getStartTime());
            itemToUpdate.setEndTime(item.getEndTime());
            itemToUpdate.setUpdatedAt(LocalDateTime.now());
            
            GroupBuyItem savedItem = groupBuyItemRepository.save(itemToUpdate);
            response.put("success", true);
            response.put("data", savedItem);
            response.put("message", "团购商品更新成功");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            String errorMessage = "更新团购商品失败";
            if (e.getMessage().contains("分类")) {
                errorMessage = "请选择商品分类";
            }
            response.put("success", false);
            response.put("message", errorMessage + ": " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 删除团购商品
     */
    @DeleteMapping("/items/{id}")
    public ResponseEntity<Map<String, Object>> deleteItem(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        Optional<GroupBuyItem> item = groupBuyItemRepository.findById(id);
        if (!item.isPresent()) {
            response.put("success", false);
            response.put("message", "团购商品不存在");
            return ResponseEntity.status(404).body(response);
        }
        
        try {
            groupBuyItemRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "团购商品删除成功");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除团购商品失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 搜索团购商品
     */
    @GetMapping("/items/search")
    public ResponseEntity<Map<String, Object>> searchItems(@RequestParam String keyword) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<GroupBuyItem> items = groupBuyItemRepository.findByNameContainingIgnoreCase(keyword);
            response.put("success", true);
            response.put("data", items);
            response.put("total", items.size());
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "搜索失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 获取热门团购商品
     */
    @GetMapping("/items/hot")
    public ResponseEntity<Map<String, Object>> getHotItems() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<GroupBuyItem> items = groupBuyItemRepository.findByStatusOrderByCurrentQuantityDesc(
                GroupBuyItem.Status.ACTIVE);
            response.put("success", true);
            response.put("data", items);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取热门商品失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 参与团购
     */
    @PostMapping("/items/{id}/join")
    public ResponseEntity<Map<String, Object>> joinGroupBuy(@PathVariable Long id, 
                                                           @RequestParam Integer quantity) {
        Map<String, Object> response = new HashMap<>();
        
        Optional<GroupBuyItem> optionalItem = groupBuyItemRepository.findById(id);
        if (!optionalItem.isPresent()) {
            response.put("success", false);
            response.put("message", "团购商品不存在");
            return ResponseEntity.status(404).body(response);
        }
        
        try {
            GroupBuyItem item = optionalItem.get();
            
            // 检查库存
            if (item.getStockQuantity() < quantity) {
                response.put("success", false);
                response.put("message", "库存不足");
                return ResponseEntity.status(400).body(response);
            }
            
            // 更新数量
            item.setCurrentQuantity(item.getCurrentQuantity() + quantity);
            item.setStockQuantity(item.getStockQuantity() - quantity);
            item.setUpdatedAt(LocalDateTime.now());
            
            GroupBuyItem savedItem = groupBuyItemRepository.save(item);
            
            response.put("success", true);
            response.put("data", savedItem);
            response.put("message", "参与团购成功");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "参与团购失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}