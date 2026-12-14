package com.claudelessons.security.attacks.sqli;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Try in the browser (after login):
 *   /find?name=AA                   -> [AA]
 *   /find?name=' OR '1'='1          -> [AA, BB]   <- injection works
 *   /find-safe?name=' OR '1'='1     -> []         <- injection blocked
 */
@RestController
public class UserLookupController {

    private final UserLookupService userLookupService;

    public UserLookupController(UserLookupService userLookupService) {
        this.userLookupService = userLookupService;
    }

    @GetMapping("/find")
    public List<AppUser> findUser(@RequestParam String name) {
        return userLookupService.findByNameUnsafe(name);
    }

    @GetMapping("/find-safe")
    public List<AppUser> findUserSafe(@RequestParam String name) {
        return userLookupService.findByNameSafe(name);
    }
}
