import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EmpEmployeeProfile } from './emp-employee-profile';

describe('EmpEmployeeProfile', () => {
  let component: EmpEmployeeProfile;
  let fixture: ComponentFixture<EmpEmployeeProfile>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EmpEmployeeProfile]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EmpEmployeeProfile);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
