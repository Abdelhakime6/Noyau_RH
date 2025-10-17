import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EmployeMain } from './employe-main';

describe('EmployeMain', () => {
  let component: EmployeMain;
  let fixture: ComponentFixture<EmployeMain>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EmployeMain]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EmployeMain);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
