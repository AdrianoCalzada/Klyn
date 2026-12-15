package com.klyn.analytics;

import com.klyn.identity.CurrentUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DashboardController {
  private final DashboardService dashboard;
  private final CurrentUser currentUser;

  public DashboardController(DashboardService dashboard, CurrentUser currentUser) {
    this.dashboard = dashboard;
    this.currentUser = currentUser;
  }

  @GetMapping("/dashboard")
  public DashboardService.DashboardResponse dashboard(@RequestParam(required = false) String month) {
    return dashboard.monthly(currentUser.id(), month);
  }
}
