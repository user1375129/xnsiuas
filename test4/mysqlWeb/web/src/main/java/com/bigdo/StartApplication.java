/**
 * @Author   
 * @Date 2022/11/28
 * @Version 1.0
 */

package com.bigdo;

import com.bigdo.netty.NettyServer;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.net.InetSocketAddress;

import static com.bigdo.netty.NettyServerHandler.nettyServer;

/**
  BigDoWeb-启动类
    创建一个新的 NettyServer 服务器
    端口为 5000
 */
@SpringBootApplication
@MapperScan(basePackages = "com.bigdo")
public class StartApplication {

    public static void main(String[] args) {
        SpringApplication.run(StartApplication.class, args);

        nettyServer = new NettyServer();
//        NettyServer nettyServer =new NettyServer("192.168.51.169",5000);
        nettyServer.start(new InetSocketAddress(8082));
    }
}
