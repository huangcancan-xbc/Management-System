package com.neusoft.education.groupbuy.repository;

import com.neusoft.education.groupbuy.entity.GroupBuyItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface GroupBuyItemRepository extends JpaRepository<GroupBuyItem, Long> {
    
    // 根据商品名称模糊查询
    List<GroupBuyItem> findByNameContainingIgnoreCase(String name);
    
    // 根据分类查询
    List<GroupBuyItem> findByCategory(GroupBuyItem.Category category);
    
    // 根据状态查询
    List<GroupBuyItem> findByStatus(GroupBuyItem.Status status);
    
    // 查询所有进行中的团购商品
    List<GroupBuyItem> findByStatusOrderByCreatedAtDesc(GroupBuyItem.Status status);
    
    // 根据价格区间查询
    List<GroupBuyItem> findByGroupPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    // 查询成功的团购（当前数量>=最小数量）
    @Query("SELECT g FROM GroupBuyItem g WHERE g.currentQuantity >= g.minQuantity")
    List<GroupBuyItem> findSuccessfulGroupBuys();
    
    // 查询即将结束的团购（24小时内）
    @Query("SELECT g FROM GroupBuyItem g WHERE g.endTime BETWEEN :now AND :tomorrow AND g.status = :status")
    List<GroupBuyItem> findEndingSoon(@Param("now") LocalDateTime now, 
                                     @Param("tomorrow") LocalDateTime tomorrow, 
                                     @Param("status") GroupBuyItem.Status status);
    
    // 按分类和状态查询
    List<GroupBuyItem> findByCategoryAndStatus(GroupBuyItem.Category category, GroupBuyItem.Status status);
    
    // 查询热门团购商品（按当前参与数量排序）
    List<GroupBuyItem> findByStatusOrderByCurrentQuantityDesc(GroupBuyItem.Status status);
    
    // 查询最新团购商品
    List<GroupBuyItem> findTop10ByStatusOrderByCreatedAtDesc(GroupBuyItem.Status status);
    
    // 统计各分类的商品数量
    @Query("SELECT g.category, COUNT(g) FROM GroupBuyItem g WHERE g.status = :status GROUP BY g.category")
    List<Object[]> countByCategory(@Param("status") GroupBuyItem.Status status);
    
    // 查询库存不足的商品
    @Query("SELECT g FROM GroupBuyItem g WHERE g.stockQuantity <= :threshold AND g.status = :status")
    List<GroupBuyItem> findLowStockItems(@Param("threshold") Integer threshold, 
                                        @Param("status") GroupBuyItem.Status status);
}