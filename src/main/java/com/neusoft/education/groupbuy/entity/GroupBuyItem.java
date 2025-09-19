package com.neusoft.education.groupbuy.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 团购商品实体类
 */
@Entity
@Table(name = "group_buy_items")
public class GroupBuyItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "商品名称不能为空")
    @Size(max = 100, message = "商品名称长度不能超过100个字符")
    @Column(name = "name", nullable = false)
    private String name;
    
    @Size(max = 500, message = "商品描述长度不能超过500个字符")
    @Column(name = "description")
    private String description;
    
    @NotNull(message = "原价不能为空")
    @DecimalMin(value = "0.01", message = "原价必须大于0")
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;
    
    @NotNull(message = "团购价不能为空")
    @DecimalMin(value = "0.01", message = "团购价必须大于0")
    @Column(name = "group_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal groupPrice = BigDecimal.ZERO;
    
    @NotNull(message = "最小团购数量不能为空")
    @Min(value = 1, message = "最小团购数量必须大于0")
    @Column(name = "min_quantity", nullable = false)
    private Integer minQuantity = 1;
    
    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能小于0")
    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 0;
    
    @Column(name = "current_quantity", nullable = false)
    private Integer currentQuantity = 0;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    @NotNull(message = "商品分类不能为空")
    private Category category;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.ACTIVE;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 商品分类枚举
    public enum Category {
        ELECTRONICS("电子产品"),
        BOOKS("图书文具"),
        CLOTHING("服装配饰"),
        FOOD("食品饮料"),
        SPORTS("运动用品"),
        DAILY("日用百货"),
        OTHER("其他");
        
        private final String description;
        
        Category(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 商品状态枚举
    public enum Status {
        ACTIVE("进行中"),
        PAUSED("已暂停"),
        COMPLETED("已完成"),
        CANCELLED("已取消");
        
        private final String description;
        
        Status(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // 构造函数
    public GroupBuyItem() {}
    
    public GroupBuyItem(String name, String description, BigDecimal price, BigDecimal groupPrice, 
                       Integer minQuantity, Integer stockQuantity, Category category) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.groupPrice = groupPrice;
        this.minQuantity = minQuantity;
        this.stockQuantity = stockQuantity;
        this.category = category;
        this.status = Status.ACTIVE;
        this.currentQuantity = 0;
    }
    
    // Getter 和 Setter 方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public BigDecimal getGroupPrice() {
        return groupPrice;
    }
    
    public void setGroupPrice(BigDecimal groupPrice) {
        this.groupPrice = groupPrice;
    }
    
    public Integer getMinQuantity() {
        return minQuantity;
    }
    
    public void setMinQuantity(Integer minQuantity) {
        this.minQuantity = minQuantity;
    }
    
    public Integer getStockQuantity() {
        return stockQuantity;
    }
    
    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }
    
    public Integer getCurrentQuantity() {
        return currentQuantity;
    }
    
    public void setCurrentQuantity(Integer currentQuantity) {
        this.currentQuantity = currentQuantity;
    }
    
    public Category getCategory() {
        return category;
    }
    
    public void setCategory(Category category) {
        this.category = category;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public LocalDateTime getStartTime() {
        return startTime;
    }
    
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
    
    public LocalDateTime getEndTime() {
        return endTime;
    }
    
    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // 计算节省金额
    public BigDecimal getSavings() {
        return price.subtract(groupPrice);
    }
    
    // 计算折扣率
    public double getDiscountRate() {
        if (price.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        return getSavings().divide(price, 4, java.math.RoundingMode.HALF_UP).doubleValue() * 100;
    }
    
    // 检查是否达到最小团购数量
    public boolean isGroupSuccess() {
        return currentQuantity >= minQuantity;
    }
}