import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
 
import { HomeComponent } from './home.component';
 
describe('HomeComponent', () => {
  let fixture: ComponentFixture<HomeComponent>;
  let component: HomeComponent;
 
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HomeComponent],
      providers: [provideRouter([])],
    }).compileComponents();
 
    fixture = TestBed.createComponent(HomeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });
 
  it('should create', () => {
    expect(component).toBeTruthy();
  });
 
  it('should show welcome text and action buttons', () => {
    const element: HTMLElement = fixture.nativeElement;
    expect(element.textContent).toContain('Bienvenue');
    expect(element.textContent).toContain('Se connecter');
    expect(element.textContent).toContain('Créer un compte');
  });
});