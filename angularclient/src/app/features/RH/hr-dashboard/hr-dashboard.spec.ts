import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HRDashboard } from './hr-dashboard';

describe('HRDashboard', () => {
  let component: HRDashboard;
  let fixture: ComponentFixture<HRDashboard>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HRDashboard]
    })
    .compileComponents();

    fixture = TestBed.createComponent(HRDashboard);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
