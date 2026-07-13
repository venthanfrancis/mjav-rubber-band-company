package com.mjav.rubberband.dto;

public class ProductDemandReportDto {

    private String productName;
    private long requestCount;
    private int percentage;

    public ProductDemandReportDto(String productName, long requestCount, int percentage) {
        this.productName = productName;
        this.requestCount = requestCount;
        this.percentage = percentage;
    }

    public String getProductName() {
        return productName;
    }

    public long getRequestCount() {
        return requestCount;
    }

    public int getPercentage() {
        return percentage;
    }
}
