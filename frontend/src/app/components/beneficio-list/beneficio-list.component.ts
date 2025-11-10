import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Beneficio, TransferenciaDTO } from '../../models/beneficio.model';
import { BeneficioService } from '../../services/beneficio.service';

@Component({
  selector: 'app-beneficio-list',
  templateUrl: './beneficio-list.component.html',
  styleUrls: ['./beneficio-list.component.css']
})
export class BeneficioListComponent implements OnInit {
  beneficios: Beneficio[] = [];
  displayedColumns: string[] = ['id', 'nome', 'descricao', 'valor', 'ativo', 'actions'];
  loading = false;
  errorMessage = '';
  showAllBeneficios = true;
  
  transferenciaForm: FormGroup;
  transferLoading = false;
  transferError = '';
  successMessage = '';

  createForm: FormGroup;
  createLoading = false;
  showCreateForm = false;

  editForm: FormGroup;
  editLoading = false;
  showEditForm = false;
  selectedBeneficio: Beneficio | null = null;

  constructor(
    private beneficioService: BeneficioService,
    private fb: FormBuilder
  ) {
    this.transferenciaForm = this.fb.group({
      fromId: ['', Validators.required],
      toId: ['', Validators.required],
      amount: ['', [Validators.required, Validators.min(0.01)]]
    });

    this.createForm = this.fb.group({
      nome: ['', Validators.required],
      descricao: [''],
      valor: ['', [Validators.required, Validators.min(0.01)]],
      ativo: [true]
    });

    this.editForm = this.fb.group({
      nome: ['', Validators.required],
      descricao: [''],
      valor: ['', [Validators.required, Validators.min(0.01)]],
      ativo: [true]
    });
  }

  ngOnInit(): void {
    this.loadBeneficios();
  }

  loadBeneficios(): void {
    this.loading = true;
    this.errorMessage = '';
    
    this.beneficioService.getAll().subscribe({
      next: (data) => {
        this.beneficios = data;
        this.loading = false;
      },
      error: (error) => {
        this.errorMessage = error.message;
        this.loading = false;
      }
    });
  }

  onTransfer(): void {
    if (this.transferenciaForm.valid) {
      this.transferLoading = true;
      this.transferError = '';
      this.successMessage = '';

      const dto: TransferenciaDTO = {
        fromId: this.transferenciaForm.value.fromId,
        toId: this.transferenciaForm.value.toId,
        amount: this.transferenciaForm.value.amount
      };

      if (dto.fromId === dto.toId) {
        this.transferError = 'Benefício de origem e destino devem ser diferentes';
        this.transferLoading = false;
        return;
      }

      this.beneficioService.transfer(dto).subscribe({
        next: () => {
          this.successMessage = 'Transferência realizada com sucesso!';
          this.transferLoading = false;
          this.transferenciaForm.reset();
          this.loadBeneficios();
          
          setTimeout(() => {
            this.successMessage = '';
          }, 5000);
        },
        error: (error: any) => {
          this.transferError = error.message;
          this.transferLoading = false;
        }
      });
    }
  }

  loadAllBeneficios(): void {
    this.showAllBeneficios = true;
    this.loadBeneficios();
  }

  loadAtivosBeneficios(): void {
    this.showAllBeneficios = false;
    this.loading = true;
    this.beneficioService.getAllAtivos().subscribe({
      next: (data: any) => {
        this.beneficios = data;
        this.loading = false;
      },
      error: (error: any) => {
        this.errorMessage = error.message;
        this.loading = false;
      }
    });
  }

  onCreate(): void {
    if (this.createForm.valid) {
      this.createLoading = true;
      this.beneficioService.create(this.createForm.value).subscribe({
        next: () => {
          this.successMessage = 'Benefício criado com sucesso!';
          this.createLoading = false;
          this.showCreateForm = false;
          this.createForm.reset({ ativo: true });
          this.loadBeneficios();
          setTimeout(() => this.successMessage = '', 3000);
        },
        error: (error: any) => {
          this.errorMessage = error.message;
          this.createLoading = false;
        }
      });
    }
  }

  onView(id: number): void {
    this.beneficioService.getById(id).subscribe({
      next: (data: any) => {
        alert(`Detalhes do Benefício:\n\nID: ${data.id}\nNome: ${data.nome}\nDescrição: ${data.descricao}\nValor: R$ ${data.valor}\nAtivo: ${data.ativo ? 'Sim' : 'Não'}`);
      },
      error: (error: any) => {
        this.errorMessage = error.message;
      }
    });
  }

  onEdit(id: number): void {
    this.beneficioService.getById(id).subscribe({
      next: (data: any) => {
        this.selectedBeneficio = data;
        this.editForm.patchValue(data);
        this.showEditForm = true;
        this.showCreateForm = false;
      },
      error: (error: any) => {
        this.errorMessage = error.message;
      }
    });
  }

  onUpdate(): void {
    if (this.editForm.valid && this.selectedBeneficio?.id) {
      this.editLoading = true;
      this.beneficioService.update(this.selectedBeneficio.id, this.editForm.value).subscribe({
        next: () => {
          this.successMessage = 'Benefício atualizado com sucesso!';
          this.editLoading = false;
          this.cancelEdit();
          this.loadBeneficios();
          setTimeout(() => this.successMessage = '', 3000);
        },
        error: (error: any) => {
          this.errorMessage = error.message;
          this.editLoading = false;
        }
      });
    }
  }

  cancelEdit(): void {
    this.showEditForm = false;
    this.selectedBeneficio = null;
    this.editForm.reset({ ativo: true });
  }

  onDelete(id: number): void {
    if (confirm('Tem certeza que deseja deletar este benefício?')) {
      this.beneficioService.delete(id).subscribe({
        next: () => {
          this.successMessage = 'Benefício deletado com sucesso!';
          this.loadBeneficios();
          setTimeout(() => this.successMessage = '', 3000);
        },
        error: (error: any) => {
          this.errorMessage = error.message;
        }
      });
    }
  }

  onInativar(id: number): void {
    if (confirm('Tem certeza que deseja inativar este benefício?')) {
      this.beneficioService.inativar(id).subscribe({
        next: () => {
          this.successMessage = 'Benefício inativado com sucesso!';
          this.loadBeneficios();
          setTimeout(() => this.successMessage = '', 3000);
        },
        error: (error: any) => {
          this.errorMessage = error.message;
        }
      });
    }
  }

  getAtivosCount(): number {
    return this.beneficios.filter(b => b.ativo).length;
  }

  getTotalSaldo(): number {
    return this.beneficios
      .filter(b => b.ativo)
      .reduce((sum, b) => sum + b.valor, 0);
  }
}
