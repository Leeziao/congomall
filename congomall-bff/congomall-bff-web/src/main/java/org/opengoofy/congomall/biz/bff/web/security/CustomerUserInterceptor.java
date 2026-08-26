/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.opengoofy.congomall.biz.bff.web.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.opengoofy.congomall.biz.bff.remote.CustomerUserRemoteService;
import org.opengoofy.congomall.biz.bff.remote.resp.UserLoginRespDTO;
import org.opengoofy.congomall.springboot.starter.convention.result.Result;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Validates customer tokens before protected BFF member APIs are invoked.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerUserInterceptor implements HandlerInterceptor {

    private static final String ACCESS_TOKEN_HEADER = "X-Access-Token";
    private static final String BEARER_PREFIX = "Bearer ";

    private final CustomerUserRemoteService customerUserRemoteService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        String accessToken = resolveAccessToken(request);
        if (!StringUtils.hasText(accessToken)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        try {
            Result<UserLoginRespDTO> result = customerUserRemoteService.checkLogin(accessToken);
            UserLoginRespDTO loginUser = result == null ? null : result.getData();
            if (result != null && result.isSuccess() && loginUser != null && loginUser.getCustomerUserId() != null) {
                request.setAttribute(CustomerUserContext.USER_ID_ATTRIBUTE, String.valueOf(loginUser.getCustomerUserId()));
                return true;
            }
        } catch (Throwable ex) {
            log.warn("Failed to validate customer access token", ex);
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return false;
    }

    private String resolveAccessToken(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.hasText(authorization)) {
            return authorization.startsWith(BEARER_PREFIX)
                    ? authorization.substring(BEARER_PREFIX.length()).trim()
                    : authorization.trim();
        }
        String accessToken = request.getHeader(ACCESS_TOKEN_HEADER);
        return StringUtils.hasText(accessToken) ? accessToken : request.getParameter("token");
    }
}
