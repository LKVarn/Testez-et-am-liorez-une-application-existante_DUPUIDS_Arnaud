import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
 
import { DashboardComponent } from './dashboard.component';
 
describe('DashboardComponent', () => {
  let fixture: ComponentFixture<DashboardComponent>;
  let component: DashboardComponent;
 
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DashboardComponent],
      providers: [provideRouter([])],
    }).compileComponents();
 
    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });
 
  it('should create', () => {
    expect(component).toBeTruthy();
  });
 
  it('should show admin area text', () => {
    const element: HTMLElement = fixture.nativeElement;
    expect(element.textContent).toContain('espace personnel');
    expect(element.textContent).toContain('Consulter la liste des utilisateurs');
  });
});