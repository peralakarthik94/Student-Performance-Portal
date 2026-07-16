package com.programmingAPI.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {


    private final CustomUserDetailsService customUserDetailsService;


    public SecurityConfig(CustomUserDetailsService customUserDetailsService) {
        this.customUserDetailsService = customUserDetailsService;
    }


    @Bean
    public org.springframework.security.core.userdetails.UserDetailsService userDetailsService() {

        return customUserDetailsService;
    }



    @Bean
    @SuppressWarnings("deprecation")
    public PasswordEncoder passwordEncoder() {

        return NoOpPasswordEncoder.getInstance();
    }



    @Bean
    public AuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();

        provider.setUserDetailsService(customUserDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }



    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {


        http
        .authenticationProvider(authenticationProvider())

        .authorizeHttpRequests(auth -> auth


            .requestMatchers(
                    "/",
                    "/login",
                    "/signup",
                    "/register",
                    "/forgot-password",
                    "/forgot-password/**",
                    "/css/**",
                    "/js/**",
                    "/images/**"
            )
            .permitAll()



            // Admin access
            .requestMatchers("/admin/**")
            .hasRole("ADMIN")



            // Student access
            .requestMatchers("/dashboard")
            .hasAnyRole("STUDENT","ADMIN")



            .requestMatchers("/performance")
            .hasRole("STUDENT")



            // Admin CRUD
            .requestMatchers(
                    "/viewStudents",
                    "/addStudent",
                    "/saveStudent",
                    "/editStudent/**",
                    "/deleteStudent/**",
                    "/performance/{id}"
            )
            .hasRole("ADMIN")
            
            .requestMatchers("/myAssignment")
            .hasRole("STUDENT")

            .requestMatchers(
                    "/assignment",
                    "/addAssignment",
                    "/saveAssignment",
                    "/deleteAssignment/**"
            )
            .hasRole("ADMIN")
            
            .requestMatchers("/myQuiz")
            .hasRole("STUDENT")

            .requestMatchers(
                    "/quiz",
                    "/addQuiz",
                    "/saveQuiz",
                    "/deleteQuiz/**"
            )
            .hasRole("ADMIN")
            
            .requestMatchers(
            	    "/prediction",
            	    "/addPrediction",
            	    "/savePrediction",
            	    "/deletePrediction/**"
            	)
            	.hasRole("ADMIN")

            .anyRequest()
            .authenticated()

        )



        .formLogin(form -> form

            .loginPage("/login")

            .loginProcessingUrl("/login")

            .usernameParameter("username")

            .passwordParameter("password")



            .successHandler((request,response,authentication)->{


                boolean isAdmin = authentication
                        .getAuthorities()
                        .stream()
                        .anyMatch(
                            authority ->
                            authority.getAuthority()
                            .equals("ROLE_ADMIN")
                        );


                if(isAdmin){

                    response.sendRedirect("/admin/dashboard");

                }
                else{

                    response.sendRedirect("/dashboard");

                }


            })

            .failureUrl("/login?error")

            .permitAll()

        )



        .logout(logout -> logout

        	    .logoutUrl("/logout")

        	    .logoutSuccessUrl("/dashboard")

        	    .permitAll()

        	);

        return http.build();

    }

}