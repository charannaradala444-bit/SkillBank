package com.skillbank.config;
import com.skillbank.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.context.annotation.*;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder(12);}
    @Bean UserDetailsService userDetailsService(UserRepository users){
        return email->users.findByEmailIgnoreCase(email).map(u->User.withUsername(u.getEmail()).password(u.getPasswordHash()).roles(u.getRole()).disabled(!u.isActive()).build()).orElseThrow(()->new UsernameNotFoundException("Account not found"));
    }
    @Bean SecurityFilterChain security(HttpSecurity http,UserRepository users) throws Exception {
        return http.authorizeHttpRequests(a->a
                .requestMatchers("/login","/register","/css/**","/js/**","/vendor/**","/favicon.ico","/health","/error").permitAll()
                .requestMatchers("/admin","/admin/**").hasRole("ADMIN")
                .requestMatchers("/dashboard","/discover","/teaching/**","/book/**","/wallet","/leaderboard").hasRole("STUDENT").anyRequest().authenticated())
            .formLogin(f->f.loginPage("/login").usernameParameter("email").defaultSuccessUrl("/",true).failureUrl("/login?error").permitAll())
            .logout(l->l.logoutUrl("/logout").logoutSuccessUrl("/login?logout").invalidateHttpSession(true).deleteCookies("JSESSIONID"))
            .addFilterBefore(new OncePerRequestFilter(){
                @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain) throws ServletException,IOException {
                    var a=SecurityContextHolder.getContext().getAuthentication();
                    if(a!=null&&a.isAuthenticated()&&!(a instanceof AnonymousAuthenticationToken)&&!users.findByEmailIgnoreCase(a.getName()).map(u->u.isActive()).orElse(false)){
                        new SecurityContextLogoutHandler().logout(req,res,a);res.sendRedirect(req.getContextPath()+"/login?disabled");return;
                    }
                    chain.doFilter(req,res);
                }
            },AuthorizationFilter.class).build();
    }
}
