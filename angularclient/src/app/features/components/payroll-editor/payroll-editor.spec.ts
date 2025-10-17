import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PayrollEditor } from './payroll-editor';

describe('PayrollEditor', () => {
  let component: PayrollEditor;
  let fixture: ComponentFixture<PayrollEditor>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PayrollEditor]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PayrollEditor);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
