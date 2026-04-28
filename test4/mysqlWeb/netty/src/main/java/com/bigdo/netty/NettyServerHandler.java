package com.bigdo.netty;

import com.bigdo.domain.CollData;
import com.bigdo.service.impl.CollDataServiceImpl;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.net.InetSocketAddress;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;

/***
 @author:   
 */
@Component
public class NettyServerHandler extends ChannelInboundHandlerAdapter {

    public static NettyServer nettyServer;

    private static ChannelHandlerContext ctx1;
    private static ChannelHandlerContext ctx2;
    private static ChannelHandlerContext ctx3;
    private static ChannelHandlerContext ctx4;
    private static ChannelHandlerContext ctx5;
    private static ChannelHandlerContext ctx6;

    /**
     * 获取实例化对象
     */
    @Autowired
    protected CollDataServiceImpl collDataService;

    private static NettyServerHandler serverHandler;

    /**
     * 配合@Component注解获取service层的bean
     */
    @PostConstruct
    public void init() {
        serverHandler = this;
        serverHandler.collDataService = this.collDataService;
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) throws Exception{

    //        System.out.println("太糟糕了，有客户端断联了...");
            // 我这里用了map来保存链接，方便给终端发消息用
    //        Map<String, ChannelId> map = ChannelManager.channelIdMap;
    //        String mapKey = "";
    //
    //        // 通过对比channel的id，知道哪个设备掉线了，然后删除
    //        for(Map.Entry<String, ChannelId> entry : map.entrySet()){
    //            mapKey = entry.getKey();
    //            ChannelId mapValue = entry.getValue();
    //            log.info("客户端{}读取超时,{}", mapKey,mapValue);
    //
    //            if(mapValue  == ctx.channel().id())
    //            {
    //                log.info("成功了{}，{}", mapKey,mapValue);
    //            }
    //        }
    //
    //        //这里执行客户端断开连接后的操作
    //        log.error("断开了链接");
    //        ctx.close();
    //
    //        if(!mapKey.equals(""))
    //        {
    //            map.remove(mapKey);
    //        }
    }

    /**
     * 客户端连接会触发
     */

    String clientIp;
    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
//        System.out.println("客户端发起连接！！！！");
        InetSocketAddress inetSocketAddress = (InetSocketAddress) ctx.channel().remoteAddress();
        clientIp = inetSocketAddress.getAddress().getHostAddress();
        System.err.println("连接 " + ctx.channel() + " 建立成功......");

        if (ctx1 == null) {
            ctx1 = ctx;
            System.out.println("客户端1已连接本服务器！");
        } else if (ctx2 == null) {
            ctx2 = ctx;
            System.out.println("客户端2已连接本服务器！");
        } else if (ctx3 == null) {
            ctx3 = ctx;
            System.out.println("客户端3已连接本服务器!");
        }  else if (ctx4 == null) {
            ctx4 = ctx;
            System.out.println("客户端4已连接本服务器!");
        }  else if (ctx5 == null) {
            ctx5 = ctx;
            System.out.println("客户端5已连接本服务器!");
        }  else if (ctx6 == null) {
            ctx6 = ctx;
            System.out.println("客户端6已连接本服务器!");
        } else {
            System.out.println("连接异常...");
//            ctx1 = null;
//            ctx2 = null;
//            ctx3 = null;
        }
    }

    /**
     * 客户端断开连接会触发
     */
    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        if (ctx == ctx1) {
            System.out.println("客户端1已断开！");
            ctx1 = null;
        } else if (ctx == ctx2) {
            System.out.println("客户端2已断开！");
            ctx2 = null;
        } else if (ctx == ctx3) {
            System.out.println("客户端3已断开！");
            ctx3 = null;
        }else if (ctx == ctx4) {
            System.out.println("客户端4已断开！");
            ctx4 = null;
        }else if (ctx == ctx5) {
            System.out.println("客户端5已断开！");
            ctx5 = null;
        }
        else if (ctx == ctx6) {
            System.out.println("客户端6已断开！");
            ctx6 = null;
        }
    }

    /**
     * 客户端发消息会触发
     */
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        System.out.println("服务器接收到客户端的---" + msg.toString());
        /**
         * 数据分发
         *  data[0]: 设备类型
         */
        String tem = msg.toString();
        String[] data = tem.split(",");
        System.out.println("数据长度: " + data.length + ", 内容: " + Arrays.toString(data));
        switch (data[0]) {
            case "0": //服务器广播自己数据
                broadcastMessage(tem);

            case "2": //安卓发来的数据: 2,0(LED0)  2,1(LED1)
                if ("0".equals(data[1])) {
                    broadcastMessage("#kg_led0$");   //LED0
                } else if ("1".equals(data[1])) {
                    broadcastMessage("#kg_led1$");   //LED1
                } else if ("2".equals(data[1])) {
                    broadcastMessage("#kg_beep$");   //LED2
                }
//                else if ("3".equals(data[1])) {
//                    broadcastMessage("#open_sr04$");   //LED3
//                }
                else if ("3".equals(data[1])) {
                    broadcastMessage("#kg_temp$");   //LED3
                }
                else if ("4".equals(data[1])) {
                    broadcastMessage("#kg_hum$");   //数码管
                }
                else if ("5".equals(data[1])) {
                    broadcastMessage("#kg_light$");   //数码管
                }
                else if ("6".equals(data[1])) {
                    broadcastMessage("#kg_sr04$");   //数码管
                }
//                HandleAndroid(ctx, data);
                break;
            case "1": //A53发来的数据: 1,temp,hum...
                HandleA53(data);
                break;
        }
    }

    /**
     * 发生异常触发
     */
    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        cause.printStackTrace();
        ctx.close();
    }

    public static void sendMessage(ChannelHandlerContext ctx, String msg) {
        ctx.writeAndFlush(msg);
    }


    /**
     * 处理A53数据
     *
     * @param data
     */
    public void HandleA53(String[] data) {
       // System.out.println("------进入HandleA53，数据长度: " + data.length +"------");
        if (data.length == 3) {
            int a = Integer.parseInt(data[1]);
            if (a == 0) {
                try {
                    CollData collData = new CollData();
                    String temp = data[2];
                    String hum = "0.00";
                    String distance = "0.00";
                    String light = "0";
                    String noise = "55.22";
                    String people = "1";
                    String water = "19";
                    String stu = "1";

                    collData.setTemp(temp);
                    collData.setHum(hum);
                    collData.setLight(light);
                    collData.setDistance(distance);
                    collData.setNoise(noise);
                    collData.setPeople(people);
                    java.util.Date zfb = new Date();
                    SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    collData.setTime(df.format(zfb));
                    collData.setStatus(clientIp);
                    /**调用业务层方法将数据写入数据库*/
                    serverHandler.collDataService.inserData(collData);
                    System.out.println("写入数据库成功！！！！");
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.out.println("抛弃该数据");
                }
            } else if (a == 1) {
                try {
                    CollData collData = new CollData();
                    String temp = "0.00";
                    String hum = data[2];
                    String distance = "0.00";
                    String light = "0";
                    String noise = "55.22";
                    String people = "1";
                    String water = "19";
                    String stu = "1";

                    collData.setTemp(temp);
                    collData.setHum(hum);
                    collData.setLight(light);
                    collData.setDistance(distance);
                    collData.setNoise(noise);
                    collData.setPeople(people);
                    java.util.Date zfb = new Date();
                    SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    collData.setTime(df.format(zfb));
                    collData.setStatus(clientIp);
                    /**调用业务层方法将数据写入数据库*/
                    serverHandler.collDataService.inserData(collData);
                    System.out.println("写入数据库成功！！！！");
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.out.println("抛弃该数据");
                }
            } else if (a == 2) {
                try {
                    CollData collData = new CollData();
                    String temp = "0.00";
                    String hum = "0.00";
                    String distance = data[2];
                    String light = "0";
                    String noise = "55.22";
                    String people = "1";
                    String water = "19";
                    String stu = "1";

                    collData.setTemp(temp);
                    collData.setHum(hum);
                    collData.setLight(light);
                    collData.setDistance(distance);
                    collData.setNoise(noise);
                    collData.setPeople(people);
                    java.util.Date zfb = new Date();
                    SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    collData.setTime(df.format(zfb));
                    collData.setStatus(clientIp);
                    /**调用业务层方法将数据写入数据库*/
                    serverHandler.collDataService.inserData(collData);
                    System.out.println("写入数据库成功！！！！");
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.out.println("抛弃该数据");
                }
            } else if (a == 3) {
                try {
                    CollData collData = new CollData();
                    String temp = "0.00";
                    String hum = "0.00";
                    String distance = "0.00";
                    String light = data[2];
                    String noise = "55.22";
                    String people = "1";
                    String water = "19";
                    String stu = "1";

                    collData.setTemp(temp);
                    collData.setHum(hum);
                    collData.setLight(light);
                    collData.setDistance(distance);
                    collData.setNoise(noise);
                    collData.setPeople(people);
                    java.util.Date zfb = new Date();
                    SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    collData.setTime(df.format(zfb));
                    collData.setStatus(clientIp);
                    /**调用业务层方法将数据写入数据库*/
                    serverHandler.collDataService.inserData(collData);
                    System.out.println("写入数据库成功！！！！");
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.out.println("抛弃该数据");
                }
            }
        } else if (data.length == 4) {
            CollData collData = new CollData();
            String temp = data[1];      // 温度
            String hum = data[2];       // 湿度
            String light = data[3];     // 光强

            collData.setTemp(temp);
            collData.setHum(hum);
            collData.setLight(light);
            collData.setAlcohol("0");
            collData.setCo2("0");
            collData.setTvoc("0");
            collData.setDistance("0.00");
            collData.setNoise("55.22");
            collData.setPeople("1");

            java.util.Date zfb = new Date();
            SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            collData.setTime(df.format(zfb));
            collData.setIp(clientIp);

            serverHandler.collDataService.inserData(collData);
            System.out.println("写入数据库成功！！！！");

        } else if (data.length == 5) {
            int a = Integer.parseInt(data[1]);
            if (a == 0) {
                try {
                    CollData collData = new CollData();
                    String temp = data[2];
                    String hum = data[3];
                    String distance = data[4];
                    String light = "0";
                    String noise = "55.22";
                    String people = "1";
                    String water = "19";
                    String stu = "1";

                    collData.setTemp(temp);
                    collData.setHum(hum);
                    collData.setLight(light);
                    collData.setDistance(distance);
                    collData.setNoise(noise);
                    collData.setPeople(people);
                    java.util.Date zfb = new Date();
                    SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    collData.setTime(df.format(zfb));
                    collData.setStatus(clientIp);
                    /**调用业务层方法将数据写入数据库*/
                    serverHandler.collDataService.inserData(collData);
                    System.out.println("写入数据库成功！！！！");
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.out.println("抛弃该数据");
                }
            } else if (a == 1) {
                try {
                    CollData collData = new CollData();
                    String temp = data[2];
                    String hum = data[3];
                    String distance = "0.00";
                    String light = data[4];
                    String noise = "55.22";
                    String people = "1";
                    String water = "19";
                    String stu = "1";

                    collData.setTemp(temp);
                    collData.setHum(hum);
                    collData.setLight(light);
                    collData.setDistance(distance);
                    collData.setNoise(noise);
                    collData.setPeople(people);
                    java.util.Date zfb = new Date();
                    SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    collData.setTime(df.format(zfb));
                    collData.setStatus(clientIp);
                    /**调用业务层方法将数据写入数据库*/
                    serverHandler.collDataService.inserData(collData);
                    System.out.println("写入数据库成功！！！！");
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.out.println("抛弃该数据");
                }
            } else if (a == 2) {
                try {
                    CollData collData = new CollData();
                    String temp = data[2];
                    String hum = "0.00";
                    String distance = data[3];
                    String light = data[4];
                    String noise = "55.22";
                    String people = "1";
                    String water = "19";
                    String stu = "1";

                    collData.setTemp(temp);
                    collData.setHum(hum);
                    collData.setLight(light);
                    collData.setDistance(distance);
                    collData.setNoise(noise);
                    collData.setPeople(people);
                    java.util.Date zfb = new Date();
                    SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    collData.setTime(df.format(zfb));
                    collData.setStatus(clientIp);
                    /**调用业务层方法将数据写入数据库*/
                    serverHandler.collDataService.inserData(collData);
                    System.out.println("写入数据库成功！！！！");
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.out.println("抛弃该数据");
                }
            } else if (a == 3) {
                try {
                    CollData collData = new CollData();
                    String temp = "0.00";
                    String hum = data[2];
                    String distance = data[3];
                    String light = data[4];
                    String noise = "55.22";
                    String people = "1";
                    String water = "19";
                    String stu = "1";

                    collData.setTemp(temp);
                    collData.setHum(hum);
                    collData.setLight(light);
                    collData.setDistance(distance);
                    collData.setNoise(noise);
                    collData.setPeople(people);
                    java.util.Date zfb = new Date();
                    SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    collData.setTime(df.format(zfb));
                    collData.setStatus(clientIp);
                    /**调用业务层方法将数据写入数据库*/
                    serverHandler.collDataService.inserData(collData);
                    System.out.println("写入数据库成功！！！！");
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.out.println("抛弃该数据");
                }
            }
        }
//        if (data.length == 6) {
//            try {
//                CollData collData = new CollData();
//                String temp = data[2];
//                String hum = data[3];
//                String distance = data[5];
//                String light = data[4];
//                String noise = "33.22";
//                String people = "1";
//                String water = "19";
//                String stu = "1";
//
//                collData.setTemp(temp);
//                collData.setHum(hum);
//                collData.setLight(light);
//                collData.setDistance(distance);
//                collData.setNoise(noise);
//                collData.setPeople(people);
//                java.util.Date zfb = new Date();
//                SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//                collData.setTime(df.format(zfb));
//                collData.setStatus(clientIp);
//                /**调用业务层方法将数据写入数据库*/
//                serverHandler.collDataService.inserData(collData);
//                System.out.println("写入数据库成功！！！！");
//            } catch (ArrayIndexOutOfBoundsException e) {
//                System.out.println("抛弃该数据");
//            }
//        }

        else if (data.length ==6) {

            try {
                //System.out.println("数据长度匹配成功,IP:"+clientIp);
                CollData collData = new CollData();
                // 根据数据格式: 1,29,66,14,865,336
                String temp = data[1];      // 温度
                String hum = data[2];       // 湿度
                String alcohol = data[3];     // 酒精
                String co2 = data[4];       // CO2
                String tvoc = data[5];      // TVOC
                //String tvoc_Status = data[6];      // TVOC状态

                // 保留其他字段的默认值
                String distance = "0.00";
                String noise = "33.22";
                String people = "1";
                String water = "19";
                String stu = "1";

                collData.setTemp(temp);
                collData.setHum(hum);
                collData.setAlcohol(alcohol);
                collData.setCo2(co2);
                collData.setTvoc(tvoc);
               // collData.setTvocStatus(tvoc_Status);
                collData.setDistance(distance);
                collData.setNoise(noise);
                collData.setPeople(people);


                java.util.Date zfb = new Date();
                SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                collData.setTime(df.format(zfb));
                collData.setIp(clientIp);

                // 添加调试信息
//                System.out.println("解析数据: temp=" + temp + ", hum=" + hum + ", light=" + light
//                        + ", co2=" + co2 + ", tvoc=" + tvoc + ", tvocStatus=" + tvoc_Status);


                serverHandler.collDataService.inserData(collData);
                System.out.println("写入数据库成功！！！！");
            } catch (ArrayIndexOutOfBoundsException e) {
                System.out.println("抛弃该数据");
            }
        }else {
            System.out.println("数据长度不匹配，当前长度: " + data.length);
        }
    }

    /**
     * 处理安卓数据
     *
     * @param ctx
     * @param data
     */
    public void HandleAndroid(ChannelHandlerContext ctx, String[] data) {
        ChannelHandlerContext ctxtemp = null;
        if (ctx == ctx1 && ctx2 != null) {
            //ctx2.writeAndFlush(msg); //将ctx1发来的数据发给ctx2
            ctxtemp = ctx2;
        } else if (ctx == ctx2) {
            //ctx1.writeAndFlush(msg); //将ctx2发来的数据发给ctx1
            ctxtemp = ctx1;
        }

        if ("0".equals(data[1])) {
            sendMessage(ctxtemp, "#2L0$");   //LED0
        } else if ("1".equals(data[1])) {
            sendMessage(ctxtemp, "#2L1$");   //LED1
        } else if ("2".equals(data[1])) {
            sendMessage(ctxtemp, "#2L2$");   //LED2
        } else if ("3".equals(data[1])) {
            sendMessage(ctxtemp, "#2L3$");   //LED3
        } else if ("4".equals(data[1])) {
            sendMessage(ctxtemp, "#2L4$");   //数码管
        }
    }

    /**
     * 服务器自己广播消息给各客户端
     *
     * @param data
     */
    public static void broadcastMessage(String data) {
        if (ctx1 != null) {
            sendMessage(ctx1, data);
        }
        if (ctx2 != null) {
            sendMessage(ctx2, data);
        }
        if (ctx3 != null) {
            sendMessage(ctx3, data);
        }
        if (ctx4 != null) {
            sendMessage(ctx4, data);
        }
        if (ctx5 != null) {
            sendMessage(ctx5, data);
        }
        if (ctx6 != null) {
            sendMessage(ctx6, data);
        }
    }

}



