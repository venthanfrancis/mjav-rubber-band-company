package com.mjav.rubberband.dto;

import java.util.List;

public class AdminReportDetailsDto {

    private List<ProductDemandReportDto> productDemand;
    private List<OutstandingInvoiceReportDto> outstandingInvoices;

    public AdminReportDetailsDto(
            List<ProductDemandReportDto> productDemand,
            List<OutstandingInvoiceReportDto> outstandingInvoices) {
        this.productDemand = productDemand;
        this.outstandingInvoices = outstandingInvoices;
    }

    public List<ProductDemandReportDto> getProductDemand() {
        return productDemand;
    }

    public List<OutstandingInvoiceReportDto> getOutstandingInvoices() {
        return outstandingInvoices;
    }
}
