import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CardDelivery } from './card-delivery';

describe('CardDelivery', () => {
  let component: CardDelivery;
  let fixture: ComponentFixture<CardDelivery>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CardDelivery],
    }).compileComponents();

    fixture = TestBed.createComponent(CardDelivery);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
