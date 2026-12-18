package com.smmagency.web;

import com.smmagency.auth.SessionUser;
import com.smmagency.exception.AppException;
import com.smmagency.exception.BusinessRuleException;
import com.smmagency.exception.NotFoundException;
import com.smmagency.exception.ValidationException;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Exception handling and common model attributes for all controllers. */
@ControllerAdvice
public class GlobalControllerAdvice {

    private static final Logger log = LoggerFactory.getLogger(GlobalControllerAdvice.class);

    @ModelAttribute("currentUser")
    public SessionUser currentUser(HttpSession session) {
        return (SessionUser) session.getAttribute(SessionUser.SESSION_KEY);
    }

    @ExceptionHandler({NotFoundException.class, NoResourceFoundException.class})
    public ModelAndView handleNotFound(Exception ex) {
        String message = ex instanceof NotFoundException ? ex.getMessage() : "Page not found";
        return errorPage(HttpStatus.NOT_FOUND, message);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ModelAndView handleWrongMethod(HttpRequestMethodNotSupportedException ex) {
        return errorPage(HttpStatus.METHOD_NOT_ALLOWED, ex.getMessage());
    }

    @ExceptionHandler({ValidationException.class, BusinessRuleException.class})
    public ModelAndView handleBadRequest(AppException ex) {
        return errorPage(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return errorPage(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again.");
    }

    private ModelAndView errorPage(HttpStatus status, String message) {
        ModelAndView mav = new ModelAndView("error");
        mav.setStatus(status);
        mav.addObject("status", status.value());
        mav.addObject("reason", status.getReasonPhrase());
        mav.addObject("message", message);
        return mav;
    }
}
