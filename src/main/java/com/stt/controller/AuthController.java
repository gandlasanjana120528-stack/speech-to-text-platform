package com.stt.controller;
import com.stt.entity.*;
import com.stt.repository.*;
import com.stt.search.LuceneIndexService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
  public record Credentials(String username,String password){}
  private final UserRepository users; private final TranscriptRepository transcripts; private final LuceneIndexService index;
  private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
  public AuthController(UserRepository u,TranscriptRepository t,LuceneIndexService i){users=u;transcripts=t;index=i;}
  @PostMapping("/register")
  public synchronized Map<String,String> register(@RequestBody Credentials c,HttpServletRequest req) throws Exception {
    if(c.username()==null||!c.username().matches("[A-Za-z0-9_]{3,30}")) throw new IllegalArgumentException("Username: 3 to 30 letters, numbers or _");
    if(c.password()==null||c.password().length()<6||c.password().length()>64) throw new IllegalArgumentException("Password: 6 to 64 characters");
    String name=c.username().toLowerCase();
    if(users.findByUsername(name).isPresent()) throw new IllegalArgumentException("That username is taken");
    boolean first=users.count()==0;
    AppUser u=new AppUser(); u.username=name; u.passwordHash=encoder.encode(c.password()); users.save(u);
    if(first) for(Transcript t:transcripts.findAll()) if(t.ownerId==null){ // keep older uploads
      t.ownerId=u.id; transcripts.save(t);
      if("COMPLETED".equals(t.transcriptionStatus)) index.index(t);
    }
    return signIn(u,req);
  }
  @PostMapping("/login")
  public Map<String,String> login(@RequestBody Credentials c,HttpServletRequest req){
    AppUser u=users.findByUsername(String.valueOf(c.username()).toLowerCase()).orElse(null);
    if(u==null||c.password()==null||!encoder.matches(c.password(),u.passwordHash)) throw new IllegalArgumentException("Wrong username or password");
    return signIn(u,req);
  }
  @GetMapping("/me")
  public Map<String,String> me(HttpServletRequest req){
    var s=req.getSession(false);
    Object name=s==null?null:s.getAttribute("name");
    return Map.of("username",name==null?"":name.toString());
  }
  @PostMapping("/logout")
  public void logout(HttpServletRequest req){ var s=req.getSession(false); if(s!=null) s.invalidate(); }
  private Map<String,String> signIn(AppUser u,HttpServletRequest req){
    var s=req.getSession(); req.changeSessionId();
    s.setAttribute("uid",u.id); s.setAttribute("name",u.username);
    return Map.of("username",u.username);
  }
}
