import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AdminService } from '../../services/admin.service';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './admin-dashboard.html'
})
export class AdminDashboard implements OnInit {
  stats: any;
  classrooms: any[] = [];

  constructor(private adminService: AdminService) {}

  ngOnInit() {
    this.adminService.getStats().subscribe({
      next: (res) => this.stats = res,
      error: (err) => console.error(err)
    });

    this.adminService.getClassrooms().subscribe({
      next: (res) => this.classrooms = res,
      error: (err) => console.error(err)
    });
  }
}
