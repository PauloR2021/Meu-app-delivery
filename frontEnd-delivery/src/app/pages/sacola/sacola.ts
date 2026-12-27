import {
  Component,
  OnInit,
  signal
} from '@angular/core';

import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';

import { SacolaService } from '../../../service/sacola.service';

import {
  TipoEntrega,
  PedidoResponse
} from '../../../models/Sacola.models';

import { Header } from '../../components/header/header';
import { Footer } from '../../components/footer/footer';

@Component({
  imports: [
    Header,
    Footer,
    FormsModule,
    RouterLink
  ],
  selector: 'app-sacola',
  styleUrl: './sacola.css',
  templateUrl: './sacola.html',
})
export class Sacola implements OnInit {

  // Controle das etapas
  readonly etapaAtual = signal<number>(1);

  // Controle da finalização
  readonly finalizando = signal(false);

  // Pedido retornado pelo backend
  readonly pedidoFinalizado =
    signal<PedidoResponse | null>(null);

  // Mensagens de erro
  readonly mensagemErro = signal('');

  // Endereço do cliente
  enderecoEntrega = '';

  constructor(
    public sacolaService: SacolaService
  ) { }

  ngOnInit(): void {
    this.sacolaService.atualizarSacola();
  }

  // Diminuir quantidade
  diminuirLanche(id: number): void {

    this.sacolaService.diminuir(id);
  }

  // Aumentar quantidade
  adicionarLanche(nome: string): void {

    this.sacolaService.adicionar(nome);
  }

  // Alterar modalidade de entrega
  alterarTipoEntrega(tipo: TipoEntrega): void {

    this.mensagemErro.set('');

    this.sacolaService.alterarTipoEntrega(tipo);
  }

  // Avançar para a próxima etapa
  avancarEtapa(): void {

    this.mensagemErro.set('');

    if (
      this.sacolaService.totalItens() === 0 ||
      this.sacolaService.alterandoEntrega() ||
      this.finalizando()
    ) {
      return;
    }

    if (this.etapaAtual() === 1) {

      if (
        this.sacolaService.tipoEntrega() === 'ENTREGA'
      ) {

        this.etapaAtual.set(2);

      } else {

        this.etapaAtual.set(3);
      }

      return;
    }

    if (this.etapaAtual() === 2) {

      if (!this.enderecoEntrega.trim()) {

        this.mensagemErro.set(
          'Informe o endereço de entrega.'
        );

        return;
      }

      this.etapaAtual.set(3);
    }
  }

  // Voltar para a etapa anterior
  voltarEtapa(): void {

    this.mensagemErro.set('');

    if (this.etapaAtual() === 3) {

      this.etapaAtual.set(
        this.sacolaService.tipoEntrega() === 'ENTREGA'
          ? 2
          : 1
      );

    } else {

      this.etapaAtual.set(1);
    }
  }

  // Registrar pedido no backend
  finalizarPedido(): void {

    this.mensagemErro.set('');

    if (
      this.finalizando() ||
      this.sacolaService.alterandoEntrega() ||
      this.etapaAtual() !== 3 ||
      this.sacolaService.totalItens() === 0
    ) {
      return;
    }

    const endereco =
      this.sacolaService.tipoEntrega() === 'ENTREGA'
        ? this.enderecoEntrega.trim()
        : null;

    if (
      this.sacolaService.tipoEntrega() === 'ENTREGA' &&
      !endereco
    ) {

      this.mensagemErro.set(
        'Informe o endereço de entrega.'
      );

      this.etapaAtual.set(2);

      return;
    }

    this.finalizando.set(true);

    this.sacolaService
      .finalizarPedido(endereco)
      .pipe(
        finalize(() => this.finalizando.set(false))
      )
      .subscribe({

        next: (response) => {

          this.pedidoFinalizado.set(response);

          console.log(
            'Pedido registrado:',
            response
          );

          this.sacolaService.novaSacola();
        },

        error: (erro) => {

          console.error(
            'Erro ao finalizar pedido:',
            erro
          );

          this.mensagemErro.set(
            'Não foi possível finalizar o pedido. Tente novamente.'
          );
        }

      });
  }
}
