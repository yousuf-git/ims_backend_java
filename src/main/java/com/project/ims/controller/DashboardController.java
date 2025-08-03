package com.project.ims.controller;

import com.project.ims.common.dto.MyApiResponse;
import com.project.ims.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*", maxAge = 3600)
@Tag(name = "Dashboard Analytics", description = "APIs for dashboard analytics and insights")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/overview")
    @Operation(summary = "Get dashboard overview", description = "Retrieves key metrics and statistics for the dashboard")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Dashboard overview retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<Object>> getDashboardOverview() {
        Object overview = dashboardService.getDashboardOverview();
        MyApiResponse<Object> response = MyApiResponse.success("Dashboard overview retrieved successfully", overview);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stock-summary")
    @Operation(summary = "Get stock summary", description = "Retrieves overall stock summary including total, available, and dispatched items")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Stock summary retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<Object>> getStockSummary() {
        Object stockSummary = dashboardService.getStockSummary();
        MyApiResponse<Object> response = MyApiResponse.success("Stock summary retrieved successfully", stockSummary);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recent-activities")
    @Operation(summary = "Get recent activities", description = "Retrieves recent stock movements and activities")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Recent activities retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<Object>> getRecentActivities(
            @Parameter(description = "Number of activities to retrieve") @RequestParam(defaultValue = "10") int limit) {
        Object activities = dashboardService.getRecentActivities(limit);
        MyApiResponse<Object> response = MyApiResponse.success("Recent activities retrieved successfully", activities);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/alerts")
    @Operation(summary = "Get system alerts", description = "Retrieves system alerts including low stock, out of stock, and other notifications")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "System alerts retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<Object>> getSystemAlerts() {
        Object alerts = dashboardService.getSystemAlerts();
        MyApiResponse<Object> response = MyApiResponse.success("System alerts retrieved successfully", alerts);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/warehouse-summary")
    @Operation(summary = "Get warehouse summary", description = "Retrieves stock summary by warehouse")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Warehouse summary retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<Object>> getWarehouseSummary() {
        Object warehouseSummary = dashboardService.getWarehouseSummary();
        MyApiResponse<Object> response = MyApiResponse.success("Warehouse summary retrieved successfully", warehouseSummary);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/monthly-trends")
    @Operation(summary = "Get monthly trends", description = "Retrieves stock movement trends for the past months")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Monthly trends retrieved successfully")
    })
    public ResponseEntity<MyApiResponse<Object>> getMonthlyTrends(
            @Parameter(description = "Number of months to analyze") @RequestParam(defaultValue = "6") int months) {
        Object trends = dashboardService.getMonthlyTrends(months);
        MyApiResponse<Object> response = MyApiResponse.success("Monthly trends retrieved successfully", trends);
        return ResponseEntity.ok(response);
    }
}
