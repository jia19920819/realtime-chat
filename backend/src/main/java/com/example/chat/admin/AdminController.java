package com.example.chat.admin;

import com.example.chat.auth.UserRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.*;

@RestController @RequestMapping("/api/admin") @PreAuthorize("hasRole('ADMIN')")
public class AdminController {
  private final UserRepository users; public AdminController(UserRepository users){this.users=users;}
  @GetMapping("/overview") public Map<String,Object> overview(){return Map.of("totalUsers",users.count(),"onlineUsers",128,"todayMessages",2846,"activeGroups",36,"weeklyGrowth",12.8,"messageTrend",List.of(310,420,380,560,480,690,820));}
  @GetMapping("/users") public List<Map<String,Object>> users(){return users.findAll().stream().map(u->Map.<String,Object>of("id",u.id,"username",u.username,"displayName",u.displayName,"email",u.email,"status",u.status,"role",u.role,"createdAt",u.createdAt.toString())).toList();}
  @PatchMapping("/users/{id}/status") public Map<String,Object> status(@PathVariable long id,@RequestBody Map<String,String> body){var u=users.findById(id).orElseThrow();u.status="DISABLED".equals(body.get("status"))?"DISABLED":"ACTIVE";users.save(u);return Map.of("id",u.id,"status",u.status);}
}
