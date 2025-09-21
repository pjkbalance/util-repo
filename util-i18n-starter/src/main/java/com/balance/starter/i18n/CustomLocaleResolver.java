package com.balance.starter.i18n;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public class CustomLocaleResolver implements LocaleResolver {
    private static final String COOKIE_NAME = "lang";
    private static final int COOKIE_MAX_AGE = 60 * 60 * 24 * 30; // 30days

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        Locale locale = getLocaleFromCookie(request)
                .orElseGet(() -> getLocaleFromParam(request)
                        .orElseGet(() -> request.getLocale() == null
                                ? Locale.SIMPLIFIED_CHINESE
                                : request.getLocale()));
        LocaleContextHolder.setLocale(locale);
        return locale;
    }

    private Optional<Locale> getLocaleFromCookie(HttpServletRequest request) {
        if (request.getCookies() == null) return Optional.empty();
        return Arrays.stream(request.getCookies())
                .filter(c -> COOKIE_NAME.equals(c.getName()))
                .map(c -> Locale.forLanguageTag(c.getValue()))
                .findFirst();
    }

    private Optional<Locale> getLocaleFromParam(HttpServletRequest request) {
        String langParam = request.getParameter("lang");
        if (langParam == null || langParam.isEmpty()) return Optional.empty();
        return Optional.of(Locale.forLanguageTag(langParam.replace("_", "-")));
    }

    @Override
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
        if (locale != null) {
            LocaleContextHolder.setLocale(locale);
            Cookie cookie = new Cookie(COOKIE_NAME, locale.toLanguageTag());
            cookie.setPath("/");
            cookie.setMaxAge(COOKIE_MAX_AGE);
            response.addCookie(cookie);
        }
    }
}