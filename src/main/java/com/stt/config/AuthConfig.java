package com.stt.config;
import jakarta.servlet.http.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;
/** Every API except /api/auth needs a logged-in session. */
@Configuration
public class AuthConfig implements WebMvcConfigurer {
  @Override public void addInterceptors(InterceptorRegistry registry){
    registry.addInterceptor(new HandlerInterceptor(){
      @Override public boolean preHandle(HttpServletRequest req,HttpServletResponse res,Object handler) throws Exception {
        var s=req.getSession(false);
        if(s!=null&&s.getAttribute("uid")!=null) return true;
        res.setStatus(401); res.setContentType("application/json");
        res.getWriter().write("{\"message\":\"Please log in\"}");
        return false;
      }
    }).addPathPatterns("/api/**").excludePathPatterns("/api/auth/**");
  }
}
