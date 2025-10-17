import { Component, signal, effect } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TimeTrackingService } from '../../../core/service/timeentry-service';

@Component({
  standalone: true,
  selector: 'app-time-tracking',
  imports: [CommonModule],
  template: `
  <div class="container">
    <h1>Time Tracking</h1>

    <div class="actions">
      <button (click)="onCheckIn()" [disabled]="loading()">Check-in</button>
      <button (click)="onCheckOut()" [disabled]="loading()">Check-out</button>
    </div>

    <div class="status" *ngIf="message()">
      <strong>Dernière action :</strong> {{ message() }}
    </div>

    <div class="history">
      <h2>Historique</h2>
      <button class="refresh" (click)="loadHistory()" [disabled]="loading()">Rafraîchir</button>

      <div *ngIf="loading()">Chargement...</div>
      <ul *ngIf="!loading() && history().length > 0">
        <li *ngFor="let line of history(); trackBy: trackByIndex">
          {{ line }}
        </li>
      </ul>
      <div *ngIf="!loading() && history().length === 0">
        Aucun enregistrement pour le moment.
      </div>
    </div>
  </div>
  `,
  styles: [`
    .container { max-width: 720px; margin: 24px auto; padding: 16px; border-radius: 16px; box-shadow: 0 8px 24px rgba(0,0,0,.06); background: #fff; }
    h1 { margin: 0 0 12px; }
    .actions { display: flex; gap: 12px; margin: 12px 0 20px; }
    button { padding: 10px 16px; border: none; border-radius: 10px; box-shadow: 0 2px 8px rgba(0,0,0,.08); cursor: pointer; }
    button:disabled { opacity: .6; cursor: not-allowed; }
    .status { margin: 10px 0 20px; padding: 10px 12px; background: #f7f7f7; border-radius: 10px; }
    .history h2 { margin: 0 0 10px; }
    .refresh { margin-bottom: 10px; }
    ul { list-style: none; padding: 0; margin: 0; display: grid; gap: 8px; }
    li { padding: 10px 12px; border-radius: 8px; background: #fafafa; border: 1px solid #eee; }
  `]
})
export class TimeTrackingComponent {
  loading = signal(false);
  message = signal<string | null>(null);
  history = signal<string[]>([]);

  constructor(private timeSrv: TimeTrackingService) {
    this.loadHistory();
  }

  loadHistory(): void {
    this.loading.set(true);
    this.timeSrv.getHistory().subscribe({
      next: (lines) => {
        this.history.set(lines || []);
        this.loading.set(false);
      },
      error: (err) => {
        this.message.set(this.httpErrorToText(err));
        this.loading.set(false);
      }
    });
  }

  onCheckIn(): void {
    this.loading.set(true);
    this.timeSrv.checkIn().subscribe({
      next: (msg) => {
        this.message.set(msg || 'Check-in effectué.');
        this.loadHistory();
      },
      error: (err) => {
        this.message.set(this.httpErrorToText(err));
        this.loading.set(false);
      }
    });
  }

  onCheckOut(): void {
    this.loading.set(true);
    this.timeSrv.checkOut().subscribe({
      next: (msg) => {
        this.message.set(msg || 'Check-out effectué.');
        this.loadHistory();
      },
      error: (err) => {
        this.message.set(this.httpErrorToText(err));
        this.loading.set(false);
      }
    });
  }

  trackByIndex = (i: number) => i;

  private httpErrorToText(err: any): string {
    if (err?.error && typeof err.error === 'string') return err.error;
    if (typeof err?.message === 'string') return err.message;
    return 'Une erreur est survenue.';
    }
}