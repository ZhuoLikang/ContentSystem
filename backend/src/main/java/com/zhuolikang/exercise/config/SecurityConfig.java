package com.zhuolikang.exercise.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setExposedHeaders(Arrays.asList("Authorization"));
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                // 禁用CSRF（跨站请求伪造）保护，因为使用JWT
                .csrf().disable()
                .cors().configurationSource(corsConfigurationSource()).and()
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .authorizeRequests()
                .antMatchers("/api/auth/login").permitAll()
                .antMatchers("/api/chat/load-messages/**").permitAll()
                .antMatchers("/api/chat/load-chatrooms").permitAll()
                .antMatchers("/api/article/searcharticles").permitAll()
                .antMatchers("/api/column/searchcolumns").permitAll()
                .antMatchers("/api/article/searcharticles").permitAll()
                .antMatchers("/api/article/getstories/**").permitAll()
                .antMatchers("/api/topic/searchtopic").permitAll()
                .antMatchers("/api/view/searchview").permitAll()
                .antMatchers("/api/topic/loadroottopics/**").permitAll()
                .antMatchers("/api/topic/loadtopicchildrentopics").permitAll()
                .antMatchers("/api/topic/loadtopicchildrenviews").permitAll()
                .antMatchers("/api/column/get/**").permitAll()
                .antMatchers("/api/column/getrootsystemcolumns").permitAll()
                .antMatchers("/api/column/getchildrencolumns").permitAll()
                .antMatchers("/api/column/getchildrenarticles").permitAll()
                .antMatchers("/api/article/getrootsystemarticles").permitAll()
                .antMatchers("/api/topic/get/**").permitAll()
                .antMatchers("/api/article/get/**").permitAll()
                .antMatchers("/api/view/searchview").permitAll()
                .antMatchers("/api/view/loadview/**").permitAll()
                .antMatchers("/api/view/getviewcomments").permitAll()
                .antMatchers("/api/view/detail/**").permitAll()
                .antMatchers("/api/view/searchview").permitAll()
                .antMatchers("/api/view/searchview").permitAll()
                .antMatchers("/api/view/searchview").permitAll()
                .antMatchers("/api/view/searchview").permitAll()
                .antMatchers("/api/view/searchview").permitAll()
                .antMatchers("/api/view/searchview").permitAll()
                .antMatchers("/api/view/searchview").permitAll()
                .antMatchers("/api/view/searchview").permitAll()
                .antMatchers("/api/view/searchview").permitAll()
                .antMatchers("/api/auth/register").permitAll()
                .antMatchers("/api/auth/logout").permitAll()
                .antMatchers("/api/auth/info").permitAll()
                .antMatchers("/api/requirements/list/**").permitAll()
                .antMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .anyRequest().authenticated()
                .and()
                .sessionManagement().disable()
                .httpBasic().disable()
                .formLogin().disable()
                .logout().disable();
    }
}

//就是要增加的一个地方就是要放行这一个所有的获取静态资源的接口，不然就像刚才获取视频就报了403错误
