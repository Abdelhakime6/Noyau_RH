import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UsersMng } from './users-mng';

describe('UsersMng', () => {
  let component: UsersMng;
  let fixture: ComponentFixture<UsersMng>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [UsersMng]
    })
    .compileComponents();

    fixture = TestBed.createComponent(UsersMng);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
