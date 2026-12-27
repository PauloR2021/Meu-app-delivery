import {
  Injectable,
  signal,
  computed
} from '@angular/core';

import {
  Observable,
  finalize
} from 'rxjs';

import { ApiService } from './api.service';

import {
  SacolaResponse,
  ItemAdicionarSacolaRequest,
  TipoEntrega,
  PedidoResponse
} from '../models/Sacola.models';

@Injectable({
  providedIn: 'root',
})
export class SacolaService {

  private readonly chaveStorage = 'sacolaId';

  private sacolaId: string;

  // Estado inicial da sacola
  private readonly sacola = signal<SacolaResponse>({
    itens: [],
    quantidadeTotal: 0,
    subtotal: 0,
    taxaEntrega: 0,
    valorTotal: 0,
    tipoEntrega: 'RETIRADA'
  });

  // Signals computados

  readonly itens = computed(
    () => this.sacola().itens
  );

  readonly totalItens = computed(
    () => this.sacola().quantidadeTotal
  );

  readonly subtotal = computed(
    () => this.sacola().subtotal
  );

  readonly taxaEntrega = computed(
    () => this.sacola().taxaEntrega
  );

  readonly valorTotal = computed(
    () => this.sacola().valorTotal
  );

  readonly tipoEntrega = computed(
    () => this.sacola().tipoEntrega
  );

  readonly alterandoEntrega = signal(false);

  constructor(private apiService: ApiService) {

    this.sacolaId = this.obterOuCriarSacolaId();

    this.atualizarSacola();
  }

  // Gerar ou recuperar UUID
  private obterOuCriarSacolaId(): string {

    let id = localStorage.getItem(this.chaveStorage);

    if (!id) {

      id = crypto.randomUUID();

      localStorage.setItem(
        this.chaveStorage,
        id
      );
    }

    return id;
  }

  // Disponibilizar UUID
  obterSacolaId(): string {

    return this.sacolaId;
  }

  // Consultar sacola no backend
  atualizarSacola(): void {

    this.apiService
      .consultarSacola(this.sacolaId)
      .subscribe({

        next: (response) => {

          this.sacola.set(response);
        },

        error: (erro) => {

          console.error(
            'Erro ao consultar sacola:',
            erro
          );
        }
      });
  }

  // Adicionar um lanche
  adicionar(
    nome: string,
    quantidade = 1
  ): void {

    const itens: ItemAdicionarSacolaRequest[] = [
      {
        nome,
        quantidade
      }
    ];

    this.apiService
      .adicionarLanchesSacola(
        this.sacolaId,
        itens
      )
      .subscribe({

        next: (response) => {

          this.sacola.set(response);
        },

        error: (erro) => {

          console.error(
            'Erro ao adicionar lanche:',
            erro
          );
        }
      });
  }

  // Diminuir quantidade de um lanche
  diminuir(id: number): void {

    this.apiService
      .diminuirLancheSacola(
        this.sacolaId,
        id
      )
      .subscribe({

        next: (response) => {

          this.sacola.set(response);
        },

        error: (erro) => {

          console.error(
            'Erro ao diminuir quantidade:',
            erro
          );
        }
      });
  }

  // Quantidade de determinado produto
  quantidadeDoProduto(id: number): number {

    const item = this.itens().find(
      item => item.id === id
    );

    return item?.quantidade ?? 0;
  }

  // Alterar modalidade de entrega
  alterarTipoEntrega(tipo: TipoEntrega): void {

    if (
      this.alterandoEntrega() ||
      this.tipoEntrega() === tipo
    ) {
      return;
    }

    this.alterandoEntrega.set(true);

    this.apiService
      .alterarTipoEntrega(
        this.sacolaId,
        tipo
      )
      .pipe(
        finalize(() => {
          this.alterandoEntrega.set(false);
        })
      )
      .subscribe({

        next: (response) => {

          this.sacola.set(response);

          console.log(
            'Tipo de entrega atualizado:',
            response
          );
        },

        error: (erro) => {

          console.error(
            'Erro ao alterar tipo de entrega:',
            erro
          );

          alert(
            'Não foi possível alterar o tipo de entrega.'
          );
        }
      });
  }

  // Finalizar pedido
  finalizarPedido(
    enderecoEntrega: string | null
  ): Observable<PedidoResponse> {

    return this.apiService.finalizarPedido(
      this.sacolaId,
      enderecoEntrega
    );
  }

  // Formatar moeda
  formatarMoeda(valor: number): string {

    return valor.toLocaleString('pt-BR', {
      style: 'currency',
      currency: 'BRL'
    });
  }

  // Criar nova sacola após finalizar pedido
  novaSacola(): void {

    this.sacolaId = crypto.randomUUID();

    localStorage.setItem(
      this.chaveStorage,
      this.sacolaId
    );

    this.sacola.set({
      itens: [],
      quantidadeTotal: 0,
      subtotal: 0,
      taxaEntrega: 0,
      valorTotal: 0,
      tipoEntrega: 'RETIRADA'
    });
  }
}
