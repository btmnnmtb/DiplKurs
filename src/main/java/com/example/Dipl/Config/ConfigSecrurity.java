    package com.example.Dipl.Config;

    import com.example.Dipl.repository.UsersRepository;
    import com.example.Dipl.service.AuditLogService;
    import lombok.RequiredArgsConstructor;
    import org.springframework.context.annotation.Bean;
    import org.springframework.context.annotation.Configuration;
    import org.springframework.http.HttpMethod;
    import org.springframework.security.authentication.AuthenticationManager;
    import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
    import org.springframework.security.config.annotation.web.builders.HttpSecurity;
    import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
    import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
    import org.springframework.security.core.userdetails.UserDetailsService;
    import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
    import org.springframework.security.crypto.password.PasswordEncoder;
    import org.springframework.security.web.SecurityFilterChain;

    @Configuration
    @EnableWebSecurity
    @RequiredArgsConstructor
    public class ConfigSecrurity {

        private final UsersRepository usersRepository;
        private final RoleBasedSuccessHandler roleBasedSuccessHandler;
        private final AuditLogService auditLogService;

        @Bean
        public SecurityFilterChain webChain(HttpSecurity http,
                                            UserDetailsService userDetailsService) throws Exception {

            http
                    .csrf(AbstractHttpConfigurer::disable)
                    .authorizeHttpRequests(auth -> auth
                                    .requestMatchers(HttpMethod.POST, "/api/mobile/auth/login",  "/api/mobile/auth/register" ,    "/api/mobile/auth/forgot-password/send-code",
                                            "/api/mobile/auth/forgot-password/reset").permitAll()
                                    .requestMatchers("/api/mobile/psychologists/**").hasRole("Студент")


                            // ===== static =====
                            .requestMatchers("/css/**", "/static/js/**", "/images/**", "/webjars/**", "/assets/**").permitAll()
                            .requestMatchers("/uploads/**").permitAll()

                            // ===== swagger =====
                            .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                            // ===== public pages =====
                            .requestMatchers("/MainPage", "/RegistrationPage", "/LoginPage", "/PsyRegPage" ,"/ForgotPassword","/ResetPassword", "/privacy-policy" ,  "/RegistrationConfirm", "/PsyRegEmailConfirm").permitAll()
                                    .requestMatchers(HttpMethod.POST, "/RegistrationPsychologist").permitAll()

                            // ===== library public =====
                            .requestMatchers(HttpMethod.GET, "/library", "/library/pdf/**").permitAll()

                            .requestMatchers(HttpMethod.POST, "/library/*/complaint").hasRole("Студент")
                                    .requestMatchers("/student/chats/**").hasRole("Студент")

                            // ===== psychologist =====
                            .requestMatchers("/psy/records/**" , "/psyMainPage").hasRole("Психолог")
                                    .requestMatchers("/psy/tests/**").hasRole("Психолог")


                                    .requestMatchers("/library/new").hasAnyRole("Психолог", "Администратор")
                            .requestMatchers(HttpMethod.GET, "/library/edit/**").hasAnyRole("Психолог", "Администратор")
                            .requestMatchers(HttpMethod.POST, "/library/**").hasAnyRole("Психолог", "Администратор")

                            .requestMatchers("/admin/**").hasRole("Администратор")


                            // ===== other =====
                                    .requestMatchers(HttpMethod.GET, "/catalog").permitAll()


    // карточки и "Подробнее" (fetch из модалки)
                                    .requestMatchers(HttpMethod.GET, "/api/psychologists/**").permitAll()

    // аватар/файлы психолога (если используешь /api/files/{id})
                                    .requestMatchers(HttpMethod.GET, "/api/files/**").permitAll()
                            .requestMatchers("/profile").permitAll()
                                    .requestMatchers("/generate-slots").permitAll()
                                    .requestMatchers("/actuator/**").permitAll()

                            .anyRequest().authenticated()
                    )

                    .formLogin(form -> form
                            .loginPage("/LoginPage")
                            .loginProcessingUrl("/login")
                            .usernameParameter("email")
                            .passwordParameter("password")
                            .successHandler(roleBasedSuccessHandler)
                            .failureUrl("/LoginPage?error=true")
                            .permitAll()
                    )
                    .logout(logout -> logout
                            .logoutUrl("/logout")
                            .addLogoutHandler((request, response, authentication) -> {
                                if (authentication != null) {
                                    String email = authentication.getName();
                                    auditLogService.logForEmail(
                                            email,
                                            "LOGOUT",
                                            "Пользователь вышел из системы: " + email
                                    );
                                }
                            })
                            .logoutSuccessUrl("/LoginPage?logout=true")
                            .invalidateHttpSession(true)
                            .clearAuthentication(true)
                            .permitAll()
                    )
                    .userDetailsService(userDetailsService);

            return http.build();
        }

        @Bean
        public UserDetailsService userDetailsService() {
            return usernameOrEmail -> usersRepository.findByEmail(usernameOrEmail)
                    .map(u -> org.springframework.security.core.userdetails.User.builder()
                            .username(u.getEmail())
                            .password(u.getPasswordHash())

                            .roles(u.getRole_id().getRoleName().trim())
                            .build()
                    )
                    .orElseThrow(() -> new RuntimeException("User not found"));
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder();
        }

        @Bean
        public AuthenticationManager authenticationManagerBean(AuthenticationConfiguration cfg) throws Exception {
            return cfg.getAuthenticationManager();
        }
    }
