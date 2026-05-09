package com.example.demo.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BCryptUtil {

        private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();
        public static String encode(String plainPassword){
            return ENCODER.encode(plainPassword);
        }
        public static boolean matches(String plainPassword,String encodedPassword){
            return ENCODER.matches(plainPassword,encodedPassword);
        }
}
