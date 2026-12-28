package com.example.chat.chat;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController @RequestMapping("/api/chats")
public class ChatController {
  private final SimpMessagingTemplate broker;
  private final AtomicLong ids=new AtomicLong(10);
  private final Map<Long,List<Map<String,Object>>> messages=new ConcurrentHashMap<>();
  public ChatController(SimpMessagingTemplate broker){this.broker=broker;}
  @GetMapping public List<Map<String,Object>> chats(){return List.of(Map.of("id",1,"name","产品设计讨论","kind","GROUP","lastMessage","新版本的交互稿已经更新","time","10:42","unread",2,"online",true),Map.of("id",2,"name","林知夏","kind","DIRECT","lastMessage","收到，我晚点看一下","time","09:18","unread",0,"online",true),Map.of("id",3,"name","研发协作群","kind","GROUP","lastMessage","周会改到下午三点","time","昨天","unread",0,"online",false));}
  @GetMapping("/{id}/messages") public List<Map<String,Object>> history(@PathVariable long id){return messages.computeIfAbsent(id,k->new ArrayList<>(List.of(Map.of("id",1,"sender","林知夏","content","大家早上好，今天我们先对一下新版本的交互方案。","time","10:30","mine",false),Map.of("id",2,"sender","我","content","好，我把最新的原型链接也整理好了。","time","10:32","mine",true),Map.of("id",3,"sender","周亦辰","content","我看过了，主要流程已经很清晰。","time","10:35","mine",false))));}
  public record Outgoing(long chatId,String sender,String content){}
  @MessageMapping("/chat.send") public void send(Outgoing m){if(m.content()==null||m.content().isBlank())return;Map<String,Object> msg=Map.of("id",ids.incrementAndGet(),"sender",m.sender()==null?"访客":m.sender(),"content",m.content().substring(0,Math.min(2000,m.content().length())),"time",Instant.now().toString(),"mine",false);messages.computeIfAbsent(m.chatId(),k->new ArrayList<>()).add(msg);broker.convertAndSend("/topic/chats/"+m.chatId(),msg);}
}
