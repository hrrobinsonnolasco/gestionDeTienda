import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GestionUserMain } from './gestion-user-main';

describe('GestionUserMain', () => {
  let component: GestionUserMain;
  let fixture: ComponentFixture<GestionUserMain>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GestionUserMain]
    })
    .compileComponents();

    fixture = TestBed.createComponent(GestionUserMain);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
