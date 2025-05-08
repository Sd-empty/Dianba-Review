package com.example.springboot101.entity;
import jakarta.persistence.*;

@Entity
@Table(name = "merchants")
public class Merchant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 100)
    private String businessHours;

    @Column(length = 200)
    private String address;

    @Column(length = 15)
    private String phone;

    @Column(nullable = false)
    private Double averageCost;

    @Column(length = 100)
    private String category; // 商家类别

    // 新增评分字段
    @Column(nullable = false) // 例如：5.00 分
    private Double rating;

    // 新增：商家提供商品的价格字段
    @Column(nullable = false)
    private Double price;  // 商家提供商品的价格

    // 新增字段：图片URL集合（逗号分隔，如 "url1,url2,url3"）
    @Column(columnDefinition = "TEXT")
    private String images;

    // 新增字段：封面图URL
    @Column(name = "cover_image_url", length = 255)
    private String coverImageUrl;

    // 新增字段：商家描述
    @Column(columnDefinition = "TEXT")
    private String description;

    // Getter & Setter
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

    public String getBusinessHours() {
        return businessHours;
    }

    public void setBusinessHours(String businessHours) {
        this.businessHours = businessHours;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Double getAverageCost() {
        return averageCost;
    }

    public void setAverageCost(Double averageCost) {
        this.averageCost = averageCost;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getCoverImageUrl() {
        return coverImageUrl;
    }

    public void setCoverImageUrl(String coverImageUrl) {
        this.coverImageUrl = coverImageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // 新增：最低价格
    @Column(nullable = false)
    private Double minPrice;

    // 新增：最高价格
    @Column(nullable = false)
    private Double maxPrice;

    public Double getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(Double minPrice) {
        this.minPrice = minPrice;
    }

    public Double getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(Double maxPrice) {
        this.maxPrice = maxPrice;
    }
}

