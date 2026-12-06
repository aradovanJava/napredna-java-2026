package hr.tecaj.knjiznica.web;

import hr.tecaj.knjiznica.servis.KnjigaNijePronadenaException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

/** Centralizirana obrada iznimki za sve HTML kontrolere. */
@ControllerAdvice(basePackages = "hr.tecaj.knjiznica.web")
public class GlobalniHandlerGresaka {

    @ExceptionHandler(KnjigaNijePronadenaException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView nijePronadena(KnjigaNijePronadenaException e, HttpServletRequest req) {
        ModelAndView mav = new ModelAndView("greska");
        mav.addObject("status", 404);
        mav.addObject("poruka", e.getMessage());
        mav.addObject("uri", req.getRequestURI());
        return mav;
    }
}
