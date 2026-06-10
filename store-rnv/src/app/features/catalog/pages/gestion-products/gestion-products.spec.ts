import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { of } from 'rxjs';
import { GestionProducts } from './gestion-products';
import { CategoriaService } from '../../service/categoria.service';
import { ProductoService } from '../../service/producto.service';

describe('GestionProducts', () => {
  let component: GestionProducts;
  let fixture: ComponentFixture<GestionProducts>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GestionProducts],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: CategoriaService,
          useValue: { getAll: () => of([]) },
        },
        {
          provide: ProductoService,
          useValue: { getAll: () => of([]) },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(GestionProducts);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
