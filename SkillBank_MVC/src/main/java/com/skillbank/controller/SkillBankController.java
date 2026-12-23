package com.skillbank.controller;

import com.skillbank.entity.*;
import com.skillbank.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataIntegrityViolationException;
import java.security.Principal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;

@Controller
public class SkillBankController {
    private final SkillBankService service;
    public SkillBankController(SkillBankService service){this.service=service;}
    private UserAccount me(Principal p){return service.byEmail(p.getName());}
    @ModelAttribute("current")
    public UserAccount current(Principal p){return p==null?null:me(p);}
    @ModelAttribute("unread")
    public long unread(Principal p){return p==null?0:service.unread(me(p).getId());}
    @GetMapping("/health") @ResponseBody public Map<String,String> health(){return Map.of("status","UP","stack","Spring MVC / Thymeleaf / JPA / MySQL");}
    @GetMapping("/login") public String login(Principal p){return p==null?"login":"redirect:/";}
    @GetMapping("/register") public String register(Principal p){return p==null?"register":"redirect:/";}
    @PostMapping("/register")
    public String register(@RequestParam("name") String name,@RequestParam("email") String email,@RequestParam("password") String password,@RequestParam("department") String dept,RedirectAttributes flash){
        return post(()->service.register(name,email,password,dept),flash,"/login","/register","Account created. Sign in to receive your 60 welcome credits.");
    }
    @GetMapping("/") public String root(Principal p){return me(p).getRole().equals("ADMIN")?"redirect:/admin":"redirect:/dashboard";}
    @GetMapping("/dashboard") public String dashboard(Principal p,Model model){
        UserAccount u=me(p);if(u.getRole().equals("ADMIN"))return "redirect:/admin";
        List<Booking> sessions=service.sessions(u.getId());model.addAttribute("recommended",service.cards(service.recommended(u)));model.addAttribute("recent",sessions.stream().limit(4).toList());
        model.addAttribute("activeCount",sessions.stream().filter(b->SkillBankService.ACTIVE.contains(b.getStatus())).count());
        model.addAttribute("completedCount",sessions.stream().filter(b->b.getStatus().equals("COMPLETED")).count());
        model.addAttribute("earned",service.transactions(u.getId()).stream().filter(w->w.getEntryType().equals("EARNED")).mapToInt(WalletEntry::getAmount).sum());
        return "dashboard";
    }
    @GetMapping("/discover") public String discover(Principal p,Model model,@RequestParam(name="q",defaultValue="") String q,@RequestParam(name="category",defaultValue="") String category){
        model.addAttribute("cards",service.cards(service.discover(me(p).getId(),q,category)));model.addAttribute("categories",SkillBankService.CATEGORIES);model.addAttribute("q",q);model.addAttribute("category",category);return "discover";
    }
    @GetMapping("/teaching") public String teaching(Principal p,Model model){model.addAttribute("skills",service.mine(me(p).getId()));return "teaching";}
    @GetMapping("/teaching/new") public String newSkill(Model m){m.addAttribute("skill",new Skill());m.addAttribute("categories",SkillBankService.CATEGORIES);m.addAttribute("levels",SkillBankService.LEVELS);return "skill-form";}
    @GetMapping("/teaching/{id}/edit") public String editSkill(Principal p,@PathVariable("id") Long id,Model m){m.addAttribute("skill",service.ownSkill(me(p).getId(),id));m.addAttribute("categories",SkillBankService.CATEGORIES);m.addAttribute("levels",SkillBankService.LEVELS);return "skill-form";}
    @PostMapping("/teaching/save")
    public String saveSkill(Principal p,@RequestParam(name="id",required=false) Long id,@RequestParam("title") String title,@RequestParam("category") String cat,@RequestParam("level") String level,@RequestParam("description") String desc,RedirectAttributes f){
        return post(()->service.saveSkill(me(p).getId(),id,title,cat,level,desc),f,"/teaching",id==null?"/teaching/new":"/teaching/"+id+"/edit","Skill saved.");
    }
    @PostMapping("/teaching/{id}/toggle") public String toggle(Principal p,@PathVariable("id") Long id,RedirectAttributes f){return post(()->service.toggleSkill(me(p).getId(),id),f,"/teaching","/teaching","Skill visibility updated.");}
    @GetMapping("/book/{id}") public String bookForm(Principal p,@PathVariable("id") Long id,Model m){
        Skill s=service.skill(id);if(!s.isActive()||!s.getTeacher().isActive()||s.getTeacher().getId().equals(me(p).getId()))throw new BusinessException("This skill is not available for booking.");
        m.addAttribute("skill",s);m.addAttribute("suggestedTime",LocalDateTime.now().plusDays(1).withSecond(0).withNano(0).toString());return "book";
    }
    @PostMapping("/book/{id}")
    public String book(Principal p,@PathVariable("id") Long id,@RequestParam("startTime") String start,@RequestParam("duration") int duration,@RequestParam("mode") String mode,@RequestParam(name="note",defaultValue="") String note,RedirectAttributes f){
        try{Booking b=service.book(me(p).getId(),id,LocalDateTime.parse(start),duration,mode,note);f.addFlashAttribute("success","Booking sent. Your time credits are reserved.");return "redirect:/sessions/"+b.getId();}
        catch(BusinessException|DateTimeParseException ex){f.addFlashAttribute("error",ex instanceof DateTimeParseException?"Choose a valid date and time.":ex.getMessage());return "redirect:/book/"+id;}
    }
    @GetMapping("/sessions") public String sessions(Principal p,@RequestParam(name="filter",defaultValue="All") String filter,Model m){
        UserAccount u=me(p);if(u.getRole().equals("ADMIN"))return "redirect:/admin?tab=Sessions";
        List<Booking> all=service.sessions(u.getId());List<Booking> result=all.stream().filter(b->switch(filter){case "Learning"->b.getLearner().getId().equals(u.getId());case "Teaching"->b.getTeacher().getId().equals(u.getId());case "All"->true;default->b.getStatus().equalsIgnoreCase(filter);}).toList();
        m.addAttribute("sessions",result);m.addAttribute("filter",filter);return "sessions";
    }
    @GetMapping("/sessions/{id}") public String session(Principal p,@PathVariable("id") Long id,Model m){
        UserAccount u=me(p);Booking b=service.session(id,u.getId());m.addAttribute("booking",b);m.addAttribute("messages",service.chat(u.getId(),id));m.addAttribute("reviewed",service.reviewed(id));
        m.addAttribute("teacher",b.getTeacher().getId().equals(u.getId()));m.addAttribute("learner",b.getLearner().getId().equals(u.getId()));m.addAttribute("canConfirm",!LocalDateTime.now().isBefore(b.getEndTime()));m.addAttribute("chatOpen",SkillBankService.ACTIVE.contains(b.getStatus()));return "session";
    }
    @PostMapping("/sessions/{id}/action")
    public String action(Principal p,@PathVariable("id") Long id,@RequestParam("action") String action,@RequestParam(name="details",defaultValue="") String details,RedirectAttributes f){
        String path="/sessions/"+id;return post(()->service.action(me(p).getId(),id,action,details),f,path,path,"Session updated.");
    }
    @PostMapping("/sessions/{id}/message")
    public String message(Principal p,@PathVariable("id") Long id,@RequestParam("body") String body,RedirectAttributes f){
        String path="/sessions/"+id;return post(()->service.message(me(p).getId(),id,body),f,path,path,"Message sent.");
    }
    @PostMapping("/sessions/{id}/review")
    public String review(Principal p,@PathVariable("id") Long id,@RequestParam("rating") int rating,@RequestParam(name="comment",defaultValue="") String comment,RedirectAttributes f){
        String path="/sessions/"+id;return post(()->service.review(me(p).getId(),id,rating,comment),f,path,path,"Review submitted.");
    }
    @GetMapping("/reviews/{id}") public String teacherReviews(@PathVariable("id") Long id,Model m){m.addAttribute("teacher",service.user(id));m.addAttribute("reviews",service.teacherReviews(id));return "reviews";}
    @GetMapping("/wallet") public String wallet(Principal p,Model m){UserAccount u=me(p);m.addAttribute("transactions",service.transactions(u.getId()));m.addAttribute("reserved",service.sessions(u.getId()).stream().filter(b->b.getLearner().getId().equals(u.getId())&&SkillBankService.ACTIVE.contains(b.getStatus())).mapToInt(Booking::getDuration).sum());return "wallet";}
    @GetMapping("/leaderboard") public String leaderboard(Model m){m.addAttribute("rows",service.leaderboard());return "leaderboard";}
    @GetMapping("/notifications") public String notifications(Principal p,Model m){m.addAttribute("notifications",service.notifications(me(p).getId()));return "notifications";}
    @PostMapping("/notifications/read") public String markRead(Principal p,RedirectAttributes f){return post(()->service.markRead(me(p).getId()),f,"/notifications","/notifications","Notifications marked as read.");}
    @GetMapping("/profile") public String profile(){return "profile";}
    @PostMapping("/profile") public String updateProfile(Principal p,@RequestParam("name") String name,@RequestParam("department") String dept,@RequestParam(name="bio",defaultValue="") String bio,@RequestParam(name="interests",defaultValue="") String interests,RedirectAttributes f){return post(()->service.updateProfile(me(p).getId(),name,dept,bio,interests),f,"/profile","/profile","Profile saved.");}
    @GetMapping("/admin") public String admin(Principal p,Model m,@RequestParam(name="tab",defaultValue="Users") String tab){
        Long id=me(p).getId();List<UserAccount> users=service.allUsers(id);List<Skill> skills=service.allSkills(id);List<Booking> sessions=service.allBookings(id);
        m.addAttribute("users",users);m.addAttribute("skills",skills);m.addAttribute("sessions",tab.equals("Disputes")?sessions.stream().filter(b->b.getStatus().equals("DISPUTED")).toList():sessions);
        m.addAttribute("tab",tab);m.addAttribute("studentCount",users.stream().filter(u->u.getRole().equals("STUDENT")).count());m.addAttribute("skillCount",skills.stream().filter(Skill::isActive).count());m.addAttribute("completed",sessions.stream().filter(b->b.getStatus().equals("COMPLETED")).count());m.addAttribute("disputes",sessions.stream().filter(b->b.getStatus().equals("DISPUTED")).count());return "admin";
    }
    @PostMapping("/admin/users/{id}/toggle") public String adminUser(Principal p,@PathVariable("id") Long id,RedirectAttributes f){return post(()->service.toggleUser(me(p).getId(),id),f,"/admin","/admin","User updated.");}
    @PostMapping("/admin/skills/{id}/toggle") public String adminSkill(Principal p,@PathVariable("id") Long id,RedirectAttributes f){return post(()->service.adminToggleSkill(me(p).getId(),id),f,"/admin?tab=Skills","/admin?tab=Skills","Skill updated.");}
    private String post(Runnable operation,RedirectAttributes flash,String successPath,String errorPath,String message){
        try{operation.run();flash.addFlashAttribute("success",message);return "redirect:"+successPath;}
        catch(BusinessException e){flash.addFlashAttribute("error",e.getMessage());return "redirect:"+errorPath;}
        catch(DataIntegrityViolationException e){flash.addFlashAttribute("error","A conflicting record already exists.");return "redirect:"+errorPath;}
    }
    @ExceptionHandler(BusinessException.class)
    public String handle(BusinessException e,RedirectAttributes flash){flash.addFlashAttribute("error",e.getMessage());return "redirect:/";}
}
