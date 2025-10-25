package com.sky.service.impl;



import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;

import org.apache.commons.lang.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {


    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private WorkspaceService workspaceService;

    /**
     * 营业额统计
     * @param begin
     * @param end
     * @return
     */
    @Override
    public TurnoverReportVO turnoverStatistics(LocalDate begin, LocalDate end) {

        List<LocalDate> dateList = new ArrayList<>();

        dateList.add(begin);

        while(!begin.equals(end)){
            begin = begin.plusDays(1);
            dateList.add(begin);
        }


        List<Double> turnoverList = new ArrayList<>();
        for(LocalDate date : dateList){
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            Map<String, Object> map = new HashMap<>();
            map.put("begin",beginTime);
            map.put("end",endTime);
            map.put("status", Orders.COMPLETED);
            Double turnover = orderMapper.sumByMap(map);

            turnoverList.add(turnover == null ? 0.0 :turnover);

        }


        return TurnoverReportVO.builder()
                .dateList(StringUtils.join(dateList,","))
                .turnoverList(StringUtils.join(turnoverList,","))
                .build();
    }


    /**
     * 用户统计
     * @param begin
     * @param end
     * @return
     */
    @Override
    public UserReportVO userStatistics(LocalDate begin, LocalDate end) {

        List<LocalDate> dateList = new ArrayList<>();

        dateList.add(begin);

        while(!begin.equals(end)){
            begin = begin.plusDays(1);
            dateList.add(begin);
        }


        List<Integer> newUserList = new ArrayList<>();
        List<Integer> totalUserList = new ArrayList<>();

        for(LocalDate date : dateList){
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            Map<String, Object> map = new HashMap<>();
            map.put("end",endTime);

            totalUserList.add(userMapper.countByMap(map));

            map.put("begin",beginTime);

            newUserList.add(userMapper.countByMap(map));


        }


        return UserReportVO.builder()
                .dateList(StringUtils.join(dateList,","))
                .newUserList(StringUtils.join(newUserList,","))
                .totalUserList(StringUtils.join(totalUserList,","))
                .build();

    }

    /**
     * 订单统计
     * @param begin
     * @param end
     * @return
     */
    @Override
    public OrderReportVO ordersStatistics(LocalDate begin, LocalDate end) {


        List<LocalDate> dateList = new ArrayList<>();

        dateList.add(begin);
        while(!begin.equals(end)){
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        List<Integer> orderCountList = new ArrayList<>();
        List<Integer> validOrderCountList = new ArrayList<>();
//        List<Double> orderCompletionRateList = new ArrayList<>();
        for(LocalDate date : dateList){

//            int i = dateList.indexOf(date);
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            Map<String, Object> map = new HashMap<>();

            map.put("begin",beginTime);
            map.put("end",endTime);

            orderCountList.add(orderMapper.countByMap(map));

            map.put("status",Orders.COMPLETED);

            validOrderCountList.add(orderMapper.countByMap(map));
//            orderCompletionRateList.add(Double.valueOf(validOrderCountList.get(i))/orderCountList.get(i));
        }

//        // 时间区间内的总订单数
//        Integer totalOrderCount = orderCountList.stream().reduce((a, b) -> a + b).get();
//        // 时间区间内的总有效订单数
//        Integer validOrderCount = validOrderCountList.stream().reduce((a, b) -> a + b).get();
//        // 订单完成率
//        Double orderCompletionRate = 0.0;
//        if (totalOrderCount != 0) {
//            orderCompletionRate = validOrderCount.doubleValue() / totalOrderCount;
//        }

        Integer totalOrderCount = 0;
        for(int i = 0; i < orderCountList.size(); i++){
            totalOrderCount+= orderCountList.get(i);
        }
        Integer validOrderCount = 0;
        for(int i = 0; i < validOrderCountList.size(); i++){
            validOrderCount+= validOrderCountList.get(i);
        }
        Double orderCompletionRate = validOrderCount.doubleValue() / totalOrderCount;



        return OrderReportVO.builder()
                .dateList(StringUtils.join(dateList,","))
                .orderCountList(StringUtils.join(orderCountList,","))
                .validOrderCountList(StringUtils.join(validOrderCountList,","))
                .orderCompletionRate(orderCompletionRate)
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .build();




    }

    /**
     * 销量排名
     * @param begin
     * @param end
     * @return
     */
    @Override
    public SalesTop10ReportVO top10(LocalDate begin, LocalDate end) {

        List<Integer> top10OrderCountList = new ArrayList<>();
        List<String> top10DishNameList = new ArrayList<>();
        List<GoodsSalesDTO> top10DishList;

        LocalDateTime beginTime = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);
        Map<String, Object> map = new HashMap<>();

        map.put("begin",beginTime);
        map.put("end",endTime);
        map.put("status",5);
        map.put("limit",10);

        top10DishList = orderDetailMapper.orderByMap(map);

//
//        for(GoodsSalesDTO goodsSalesDTO : top10DishList){
//            top10DishNameList.add(goodsSalesDTO.getName());
//            top10OrderCountList.add(goodsSalesDTO.getNumber());
//            System.out.println(goodsSalesDTO);
//            System.out.println(goodsSalesDTO.getName());
//            System.out.println(goodsSalesDTO.getNumber());
//        }


//        top10DishList.forEach(goodsSalesDTO -> {
//            top10DishNameList.add(goodsSalesDTO.getName());
//            top10OrderCountList.add(goodsSalesDTO.getNumber());
//        });

        top10DishNameList=top10DishList.stream().map(GoodsSalesDTO::getName).collect(Collectors.toList());
        top10OrderCountList=top10DishList.stream().map(GoodsSalesDTO::getNumber).collect(Collectors.toList());



        return  SalesTop10ReportVO.builder()
                .nameList(StringUtils.join(top10DishNameList,","))
                .numberList(StringUtils.join(top10OrderCountList,","))
                .build();
    }

    /**
     * 导出数据
     * @param response
     */
    @Override
    public void export(HttpServletResponse response) {
        // 1. 根据时间区间查询订单数据
        LocalDate begin=LocalDate.now().minusDays(30);
        LocalDate end=LocalDate.now().minusDays(1);


        BusinessDataVO businessDataVO = workspaceService.getBusinessData(LocalDateTime.now().minusDays(30), LocalDateTime.now().minusDays(1));

        // 2.POI将数据写入到excel文件里面去
        InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream("template/运营数据报表模板.xlsx");

        try {
            XSSFWorkbook excel =new XSSFWorkbook(inputStream);

            XSSFSheet sheet = excel.getSheet("Sheet1");

            sheet.getRow(1).getCell(1).setCellValue("时间："+begin+"至"+end);

            //获得第4行
            XSSFRow row = sheet.getRow(3);
            row.getCell(2).setCellValue(businessDataVO.getTurnover());
            row.getCell(4).setCellValue(businessDataVO.getOrderCompletionRate());
            row.getCell(6).setCellValue(businessDataVO.getNewUsers());

            //获得第5行
            row = sheet.getRow(4);
            row.getCell(2).setCellValue(businessDataVO.getValidOrderCount());
            row.getCell(4).setCellValue(businessDataVO.getUnitPrice());

            //填充明细数据
            for (int i = 0; i < 30; i++) {
                LocalDate date = begin.plusDays(i);
                //查询某一天的营业数据
                BusinessDataVO businessData = workspaceService.getBusinessData(LocalDateTime.of(date, LocalTime.MIN), LocalDateTime.of(date, LocalTime.MAX));

                //获得某一行
                row = sheet.getRow(7 + i);
                row.getCell(1).setCellValue(date.toString());
                row.getCell(2).setCellValue(businessData.getTurnover());
                row.getCell(3).setCellValue(businessData.getValidOrderCount());
                row.getCell(4).setCellValue(businessData.getOrderCompletionRate());
                row.getCell(5).setCellValue(businessData.getUnitPrice());
                row.getCell(6).setCellValue(businessData.getNewUsers());

            }

            OutputStream outputStream = response.getOutputStream();
            excel.write(outputStream);

            outputStream.close();
            excel.close();


        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }
}
