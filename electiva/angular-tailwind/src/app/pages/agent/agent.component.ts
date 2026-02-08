import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth.service';
import { ClientAgentComponent } from './client-agent/client-agent.component';
import { AdminAgentComponent } from './admin-agent/admin-agent.component';

@Component({
  selector: 'app-agent',
  standalone: true,
  imports: [CommonModule, ClientAgentComponent, AdminAgentComponent],
  template: `
    <div class="min-h-screen">
      <app-client-agent *ngIf="authService.isClient()"></app-client-agent>
      <app-admin-agent *ngIf="authService.isAdmin()"></app-admin-agent>
    </div>
  `,
})
export class AgentComponent implements OnInit {
  constructor(public authService: AuthService) {}

  ngOnInit() {
    // Component initialization
  }
}
