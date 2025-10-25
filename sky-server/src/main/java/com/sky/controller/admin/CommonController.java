package com.sky.controller.admin;


import com.aliyun.oss.model.MultipartUpload;
import com.sky.constant.MessageConstant;
import com.sky.result.Result;
import com.sky.utils.LocalStorageUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * 通用接口
 */
@RestController
@RequestMapping("/admin/common")
@Api(tags = "通用接口")
@Slf4j
public class CommonController {

    @Autowired
    private LocalStorageUtil localStorageUtil;

    @PostMapping("/upload")
    @ApiOperation("文件上传")
    public Result<String> upload(MultipartFile file){
        log.info("文件上传:{}",file);

        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        //原始文件名
        String originalFileName= file.getOriginalFilename();
//        //截取原始文件名的后缀
//        String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
//        //构建新的文件名
//        String objectName= UUID.randomUUID().toString()+extension;
//
//        //回显的路径
//        String filePath=

        String objectName = LocalStorageUtil.generateRandomFileName(originalFileName);
        String filePath = null;
        try {
            filePath = localStorageUtil.upload(file.getBytes(), objectName);
            return Result.success(filePath);

        } catch (IOException e) {
           log.info("文件上传失败:{}",e);
        }


        return Result.error(MessageConstant.UPLOAD_FAILED);
    }

}
