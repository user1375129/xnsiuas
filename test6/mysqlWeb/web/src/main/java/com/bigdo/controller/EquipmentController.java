package com.bigdo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import static com.bigdo.netty.NettyServerHandler.broadcastMessage;

/**
 * @作者：  
 * @创建时间： 2023/2/25
 * @版本： 1.0
 * @描述： 外设控制controller
 */
@Controller
public class EquipmentController {

    /**
     * web前端发送数据
     *
     */

    @ResponseBody
    @GetMapping("/changeLED")
    public String changeLED(String status) {
        try {
            if ("true".equals(status)) {
                System.out.println("[LED] ==>【open】");
            }else {
                System.out.println("[LED] ==>【close】");
            }
            broadcastMessage("#2L0$");
        }catch (Exception e){
            System.out.println(e);
            return "fail";
        }
        return "success";
    }

    @ResponseBody
    @GetMapping("/changeBEEP")
    public String changeBEEP(String status) {
        try {
            if ("true".equals(status)) {
                System.out.println("[BEEP] ==>【open】");
            }else {
                System.out.println("[BEEP] ==>【close】");
            }
            broadcastMessage("#2L4$");
        }catch (Exception e){
            System.out.println(e);
            return "fail";
        }
        return "success";
    }
}
