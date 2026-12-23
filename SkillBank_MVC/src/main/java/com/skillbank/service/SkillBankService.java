package com.skillbank.service;

import com.skillbank.entity.*;
import com.skillbank.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import java.time.LocalDateTime;
import java.util.*;
import java.nio.charset.StandardCharsets;

@Service
@Transactional(readOnly=true)
public class SkillBankService {
    public static final List<String> CATEGORIES=List.of("Programming","Design","Languages","Academics","Career","Creative","Other");
    public static final List<String> LEVELS=List.of("Beginner","Intermediate","Advanced");
    public static final Set<String> ACTIVE=Set.of("PENDING","ACCEPTED","DISPUTED");
    private final UserRepository users;
    private final SkillRepository skills;
    private final BookingRepository bookings;
    private final WalletRepository wallet;
    private final ReviewRepository reviews;
    private final NotificationRepository notifications;
    private final MessageRepository messages;
    private final PasswordEncoder encoder;

    public SkillBankService(UserRepository users,SkillRepository skills,BookingRepository bookings,WalletRepository wallet,
                           ReviewRepository reviews,NotificationRepository notifications,MessageRepository messages,PasswordEncoder encoder) {
        this.users=users;this.skills=skills;this.bookings=bookings;this.wallet=wallet;
        this.reviews=reviews;this.notifications=notifications;this.messages=messages;this.encoder=encoder;
    }
    private static void require(boolean condition,String message){if(!condition) throw new BusinessException(message);}
    private static String clean(String value,int max,boolean required,String label){
        String s=value==null?"":value.trim(); require((!required||!s.isEmpty())&&s.length()<=max,label+" is required or too long (max "+max+").");return s;
    }
    private UserAccount student(Long id){UserAccount u=user(id);require(u.isActive()&&u.getRole().equals("STUDENT"),"This action requires an active student account.");return u;}
    private void admin(Long id){UserAccount u=user(id);require(u.isActive()&&u.getRole().equals("ADMIN"),"Administrator access is required.");}
    public UserAccount user(Long id){return users.findById(id).orElseThrow(()->new BusinessException("User not found."));}
    public UserAccount byEmail(String email){return users.findByEmailIgnoreCase(email).orElseThrow(()->new BusinessException("Account not found."));}
    public Skill skill(Long id){return skills.findById(id).orElseThrow(()->new BusinessException("Skill not found."));}
    public Booking session(Long id,Long viewer){
        Booking b=bookings.findById(id).orElseThrow(()->new BusinessException("Session not found."));
        UserAccount u=user(viewer);
        require(u.getRole().equals("ADMIN")||b.getTeacher().getId().equals(viewer)||b.getLearner().getId().equals(viewer),"This session is not yours.");
        return b;
    }
    private UserAccount lockUser(Long id){return users.lockById(id).orElseThrow(()->new BusinessException("User not found."));}
    private Map<Long,UserAccount> lockPair(Long first,Long second){
        Map<Long,UserAccount> map=new HashMap<>();
        for(Long id:new TreeSet<>(List.of(first,second))) map.put(id,lockUser(id));
        return map;
    }
    private Booking lockBooking(Long id){return bookings.lockById(id).orElseThrow(()->new BusinessException("Session not found."));}
    private void ledger(UserAccount u,Booking b,int amount,String type,String desc){
        WalletEntry w=new WalletEntry();w.setUser(u);w.setBooking(b);w.setAmount(amount);w.setEntryType(type);w.setDescription(desc);wallet.save(w);
    }
    private void notify(UserAccount u,String msg){Notification n=new Notification();n.setUser(u);n.setMessage(msg);notifications.save(n);}
    @Transactional
    public void register(String name,String email,String password,String department){
        email=clean(email,160,true,"Email").toLowerCase(Locale.ROOT);
        require(email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"),"Enter a valid email.");
        require(password!=null&&password.length()>=8&&password.getBytes(StandardCharsets.UTF_8).length<=72,"Use a password of 8–72 bytes.");
        require(!users.existsByEmailIgnoreCase(email),"This email is already registered.");
        UserAccount u=new UserAccount();u.setName(clean(name,100,true,"Name"));u.setEmail(email);u.setDepartment(clean(department,100,true,"Department"));u.setPasswordHash(encoder.encode(password));users.save(u);
        ledger(u,null,60,"WELCOME","Welcome credits");
    }
    @Transactional
    public void updateProfile(Long id,String name,String department,String bio,String interests){
        UserAccount u=user(id);u.setName(clean(name,100,true,"Name"));u.setDepartment(clean(department,100,true,"Department"));u.setBio(clean(bio,600,false,"Bio"));u.setInterests(clean(interests,400,false,"Interests"));
    }
    public List<Skill> discover(Long user,String search,String category){
        String t="%"+(search==null?"":search.trim().toLowerCase(Locale.ROOT))+"%";
        return skills.discover(user,category==null?"":category,t);
    }
    public List<Skill> mine(Long id){return skills.findByTeacherIdOrderByIdDesc(id);}
    public List<Map<String,Object>> cards(List<Skill> list){
        List<Map<String,Object>> result=new ArrayList<>();
        for(Skill s:list){Object[] stat=reviews.stats(s.getTeacher().getId()).get(0);double avg=((Number)stat[0]).doubleValue();long n=((Number)stat[1]).longValue();
            result.add(Map.of("skill",s,"rating",n==0?"New":String.format(Locale.ROOT,"%.1f",avg),"count",n));}
        return result;
    }
    public List<Skill> recommended(UserAccount u){
        List<Skill> found=new ArrayList<>(discover(u.getId(),"",""));
        List<String> interests=Arrays.stream(u.getInterests().toLowerCase(Locale.ROOT).split(",")).map(String::trim).filter(s->!s.isEmpty()).toList();
        found.sort(Comparator.comparingLong((Skill s)->interests.stream().filter(i->(s.getTitle()+" "+s.getCategory()+" "+s.getDescription()).toLowerCase(Locale.ROOT).contains(i)).count()).reversed());
        return found.stream().limit(3).toList();
    }
    public Skill ownSkill(Long user,Long id){Skill s=skill(id);require(s.getTeacher().getId().equals(user),"You do not own this skill.");return s;}
    @Transactional
    public void saveSkill(Long user,Long id,String title,String category,String level,String description){
        UserAccount u=student(user);
        require(CATEGORIES.contains(category),"Choose a valid category.");require(LEVELS.contains(level),"Choose a valid level.");
        Skill s=id==null?new Skill():ownSkill(user,id);s.setTeacher(u);s.setTitle(clean(title,100,true,"Title"));s.setCategory(category);s.setLevel(level);s.setDescription(clean(description,1000,true,"Description"));skills.save(s);
    }
    @Transactional
    public void toggleSkill(Long user,Long id){
        student(user);Skill s=skills.lockById(id).orElseThrow(()->new BusinessException("Skill not found."));require(s.getTeacher().getId().equals(user),"You do not own this skill.");s.setActive(!s.isActive());
    }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public Booking book(Long learnerId,Long skillId,LocalDateTime start,int duration,String mode,String note){
        Long teacherId=skills.teacherId(skillId).orElseThrow(()->new BusinessException("Skill not found."));
        require(!teacherId.equals(learnerId),"You cannot book your own skill.");
        Map<Long,UserAccount> locked=lockPair(learnerId,teacherId);UserAccount learner=locked.get(learnerId),teacher=locked.get(teacherId);
        require(learner.isActive()&&learner.getRole().equals("STUDENT")&&teacher.isActive()&&teacher.getRole().equals("STUDENT"),"Both participants must be active students.");
        Skill s=skills.lockById(skillId).orElseThrow(()->new BusinessException("Skill not found."));
        require(s.isActive(),"This skill is not currently available.");
        require(List.of(30,60,90).contains(duration),"Choose 30, 60 or 90 minutes.");
        require(start!=null&&start.isAfter(LocalDateTime.now()),"Choose a future session time.");
        require(List.of("ONLINE","IN_PERSON").contains(mode),"Choose a valid session mode.");
        LocalDateTime end=start.plusMinutes(duration);
        require(bookings.conflicts(List.of(learnerId,teacherId),start,end)==0,"One of you already has a session at this time.");
        require(learner.getBalance()>=duration,"Not enough available time credits.");
        learner.setBalance(learner.getBalance()-duration);
        Booking b=new Booking();b.setSkill(s);b.setLearner(learner);b.setTeacher(teacher);b.setStartTime(start);b.setEndTime(end);b.setDuration(duration);b.setMode(mode);b.setNote(clean(note,500,false,"Note"));bookings.save(b);
        ledger(learner,b,-duration,"RESERVED","Credits reserved for session");
        notify(teacher,"New booking request from "+learner.getName()+".");return b;
    }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public void action(Long viewer,Long id,String action,String details){
        List<Object[]> pair=bookings.participants(id);require(!pair.isEmpty(),"Session not found.");
        Long learnerId=(Long)pair.get(0)[0],teacherId=(Long)pair.get(0)[1];
        Map<Long,UserAccount> locked=lockPair(learnerId,teacherId);
        UserAccount learner=locked.get(learnerId),teacher=locked.get(teacherId);
        Booking b=lockBooking(id);
        boolean isLearner=viewer.equals(learnerId),isTeacher=viewer.equals(teacherId),isAdmin=user(viewer).getRole().equals("ADMIN");
        require(isLearner||isTeacher||isAdmin,"This session is not yours.");
        String status=b.getStatus();UserAccount other=isLearner?teacher:learner;
        switch(action){
            case "ACCEPT" -> {require(isTeacher&&status.equals("PENDING"),"Only the teacher can accept a pending request.");require(b.getStartTime().isAfter(LocalDateTime.now()),"The request has expired.");b.setMeeting(clean(details,300,true,"Meeting details"));b.setStatus("ACCEPTED");notify(learner,"Booking #"+id+" accepted.");}
            case "DECLINE","CANCEL" -> {boolean allowed=action.equals("DECLINE")?isTeacher&&status.equals("PENDING"):(isLearner||isTeacher)&&Set.of("PENDING","ACCEPTED").contains(status)&&!b.isLearnerConfirmed()&&!b.isTeacherConfirmed();require(allowed,"This session cannot be cancelled now.");refund(b,learner,action.equals("DECLINE")?"DECLINED":"CANCELLED");notify(other,"Booking #"+id+" "+b.getStatus().toLowerCase(Locale.ROOT)+".");}
            case "CONFIRM" -> {require((isLearner||isTeacher)&&status.equals("ACCEPTED"),"Only participants in an accepted session can confirm.");require(!LocalDateTime.now().isBefore(b.getEndTime()),"Confirmation opens after the scheduled session ends.");require(!(isLearner?b.isLearnerConfirmed():b.isTeacherConfirmed()),"You already confirmed.");if(isLearner)b.setLearnerConfirmed(true);else b.setTeacherConfirmed(true);if(b.isLearnerConfirmed()&&b.isTeacherConfirmed()){pay(b,teacher);notify(learner,"Booking #"+id+" completed.");notify(teacher,"You earned "+b.getDuration()+" credits!");}else notify(other,"The other participant confirmed booking #"+id+".");}
            case "DISPUTE" -> {require((isLearner||isTeacher)&&status.equals("ACCEPTED"),"Only participants can dispute an accepted session.");b.setDisputeReason(clean(details,500,true,"Reason"));b.setStatus("DISPUTED");notify(other,"Booking #"+id+" requires administrator review.");}
            case "PAY","REFUND" -> {require(isAdmin&&status.equals("DISPUTED"),"Only the administrator can resolve disputed sessions.");if(action.equals("PAY"))pay(b,teacher);else refund(b,learner,"CANCELLED");notify(learner,"Administrator resolved dispute #"+id+".");notify(teacher,"Administrator resolved dispute #"+id+".");}
            default -> throw new BusinessException("Invalid session action.");
        }
    }
    private void pay(Booking b,UserAccount teacher){teacher.setBalance(teacher.getBalance()+b.getDuration());b.setStatus("COMPLETED");ledger(teacher,b,b.getDuration(),"EARNED","Teaching session completed");}
    private void refund(Booking b,UserAccount learner,String status){learner.setBalance(learner.getBalance()+b.getDuration());b.setStatus(status);ledger(learner,b,b.getDuration(),"REFUND","Session credit refund");}
    public List<Booking> sessions(Long user){return bookings.forUser(user);}
    public List<WalletEntry> transactions(Long user){return wallet.findByUserIdOrderByIdDesc(user);}
    public List<Review> teacherReviews(Long teacher){return reviews.findByTeacherIdOrderByIdDesc(teacher);}
    public boolean reviewed(Long id){return reviews.existsByBookingId(id);}
    @Transactional
    public void review(Long user,Long id,int rating,String comment){
        Booking b=lockBooking(id);require(b.getLearner().getId().equals(user)&&b.getStatus().equals("COMPLETED"),"Only a learner of a completed session can review.");
        require(!reviews.existsByBookingId(id),"You already reviewed this session.");require(rating>=1&&rating<=5,"Choose a rating from 1 to 5.");
        Review r=new Review();r.setBooking(b);r.setLearner(b.getLearner());r.setTeacher(b.getTeacher());r.setRating(rating);r.setComment(clean(comment,500,false,"Comment"));reviews.save(r);notify(b.getTeacher(),"You received a new review.");
    }
    public List<Message> chat(Long user,Long id){session(id,user);return messages.findByBookingIdOrderByIdAsc(id);}
    @Transactional
    public void message(Long user,Long id,String body){
        student(user);Booking b=lockBooking(id);
        require(b.getLearner().getId().equals(user)||b.getTeacher().getId().equals(user),"This session is not yours.");require(ACTIVE.contains(b.getStatus()),"Session messaging is closed.");
        Message m=new Message();m.setBooking(b);m.setSender(user(user));m.setBody(clean(body,1000,true,"Message"));messages.save(m);
        notify(b.getLearner().getId().equals(user)?b.getTeacher():b.getLearner(),"New message for booking #"+id+".");
    }
    public List<Notification> notifications(Long id){return notifications.findTop100ByUserIdOrderByIdDesc(id);}
    public long unread(Long id){return notifications.countByUserIdAndSeenFalse(id);}
    @Transactional public void markRead(Long id){notifications.markRead(id);}
    public List<Map<String,Object>> leaderboard(){
        Map<Long,long[]> totals=new HashMap<>();for(Object[] row:bookings.teachingTotals())totals.put((Long)row[0],new long[]{((Number)row[1]).longValue(),((Number)row[2]).longValue()});
        List<Map<String,Object>> result=new ArrayList<>();
        for(UserAccount u:users.findByRoleAndActiveTrueOrderByNameAsc("STUDENT")){long[] t=totals.getOrDefault(u.getId(),new long[]{0,0});result.add(Map.of("user",u,"sessions",t[0],"minutes",t[1]));}
        result.sort(Comparator.comparingLong((Map<String,Object> m)->((Number)m.get("minutes")).longValue()).reversed());return result.stream().limit(20).toList();
    }
    public List<UserAccount> allUsers(Long viewer){admin(viewer);return users.findAllByOrderByIdDesc();}
    public List<Skill> allSkills(Long viewer){admin(viewer);return skills.findAllByOrderByIdDesc();}
    public List<Booking> allBookings(Long viewer){admin(viewer);return bookings.findAllByOrderByIdDesc();}
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public void toggleUser(Long viewer,Long target){
        admin(viewer);UserAccount u=lockUser(target);require(u.getRole().equals("STUDENT"),"Only student accounts can be suspended.");
        if(u.isActive())require(bookings.ongoing(target)==0,"Resolve active sessions before suspending this student.");u.setActive(!u.isActive());
    }
    @Transactional
    public void adminToggleSkill(Long viewer,Long id){admin(viewer);Skill s=skills.lockById(id).orElseThrow(()->new BusinessException("Skill not found."));s.setActive(!s.isActive());}
    @Transactional
    public void seedDemo(){
        UserAccount charan=demo("Charan","charan","Computer Science","STUDENT");
        UserAccount maya=demo("Maya Patel","maya","Design","STUDENT");
        UserAccount arjun=demo("Arjun Rao","arjun","Computer Science","STUDENT");
        UserAccount neha=demo("Neha Sharma","neha","Business","STUDENT");
        UserAccount dev=demo("Dev Kumar","dev","Media","STUDENT");demo("SkillBank Admin","admin","Administration","ADMIN");
        seedSkill(charan,"Java fundamentals","Programming","Beginner","Learn classes, objects, loops and methods through hands-on coding exercises.");
        seedSkill(maya,"UI/UX design with Figma","Design","Beginner","Design a clean website layout, work with components and create a clickable prototype.");
        seedSkill(arjun,"Python for data analysis","Programming","Intermediate","Explore data using Python, pandas and practical exercises.");
        seedSkill(arjun,"SQL & database design","Programming","Beginner","Learn relational tables, joins, keys and queries with practical examples.");
        seedSkill(neha,"Public speaking & presentations","Career","Beginner","Practice speaking clearly, organizing a presentation and building confidence.");
        seedSkill(dev,"Video editing essentials","Creative","Beginner","Learn basic editing, cuts and transitions using your preferred editor.");
    }
    private UserAccount demo(String name,String prefix,String dept,String role){
        String email=prefix+"@skillbank.test";var existing=users.findByEmailIgnoreCase(email);if(existing.isPresent())return existing.get();
        UserAccount u=new UserAccount();u.setName(name);u.setEmail(email);u.setDepartment(dept);u.setRole(role);u.setBalance(role.equals("ADMIN")?0:60);u.setPasswordHash(encoder.encode(role.equals("ADMIN")?"Admin@123":"Student@123"));users.save(u);if(role.equals("STUDENT"))ledger(u,null,60,"WELCOME","Welcome credits");return u;
    }
    private void seedSkill(UserAccount u,String title,String cat,String level,String desc){if(skills.existsByTeacherIdAndTitle(u.getId(),title))return;Skill s=new Skill();s.setTeacher(u);s.setTitle(title);s.setCategory(cat);s.setLevel(level);s.setDescription(desc);skills.save(s);}
}
