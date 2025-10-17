import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RhMain } from './rh-main';

describe('RhMain', () => {
  let component: RhMain;
  let fixture: ComponentFixture<RhMain>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RhMain]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RhMain);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
