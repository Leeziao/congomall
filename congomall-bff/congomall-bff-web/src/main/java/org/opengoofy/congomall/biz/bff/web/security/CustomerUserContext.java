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

import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;

/**
 * Request-scoped authenticated customer identity.
 */
public final class CustomerUserContext {

    public static final String USER_ID_ATTRIBUTE = CustomerUserContext.class.getName() + ".USER_ID";

    private CustomerUserContext() {
    }

    public static String requireUserId(HttpServletRequest request) {
        Object userId = request.getAttribute(USER_ID_ATTRIBUTE);
        if (userId == null || !StringUtils.hasText(userId.toString())) {
            throw new IllegalStateException("Authenticated customer is required");
        }
        return userId.toString();
    }
}
