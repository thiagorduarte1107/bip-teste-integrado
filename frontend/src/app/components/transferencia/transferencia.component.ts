import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Beneficio, TransferenciaDTO } from '../../models/beneficio.model';
import { BeneficioService } from '../../services/beneficio.service';

@Component({
  selector: 'app-transferencia',
  templateUrl: './transferencia.component.html',
  styleUrls: ['./transferencia.component.css']
})
export class TransferenciaComponent implements OnInit {
  transferenciaForm: FormGroup;
  beneficios: Beneficio[] = [];
  loading = false;
  errorMessage = '';
  successMessage = '';

  constructor(
    private fb: FormBuilder,
    private beneficioService: BeneficioService
  ) {
    this.transferenciaForm = this.fb.group({
      fromId: ['', Validators.required],
      toId: ['', Validators.required],
      amount: ['', [Validators.required, Validators.min(0.01)]]
    });
  }

  ngOnInit(): void {
    this.loadBeneficios();
  }

  loadBeneficios(): void {
    this.beneficioService.getAllAtivos().subscribe({
      next: (data) => {
        this.beneficios = data;
      },
      error: (error) => {
        this.errorMessage = error.message;
      }
    });
  }

  onSubmit(): void {
    if (this.transferenciaForm.valid) {
      this.loading = true;
      this.errorMessage = '';
      this.successMessage = '';

      const dto: TransferenciaDTO = this.transferenciaForm.value;

      if (dto.fromId === dto.toId) {
        this.errorMessage = 'Benefício de origem e destino devem ser diferentes';
        this.loading = false;
        return;
      }

      this.beneficioService.transfer(dto).subscribe({
        next: () => {
          this.successMessage = 'Transferência realizada com sucesso!';
          this.loading = false;
          this.transferenciaForm.reset();
          this.loadBeneficios();
        },
        error: (error) => {
          this.errorMessage = error.message;
          this.loading = false;
        }
      });
    }
  }

  getBeneficioById(id: number): Beneficio | undefined {
    return this.beneficios.find(b => b.id === id);
  }
}
