
import {
  Component,
  OnDestroy,
  signal,
  ElementRef,
  ViewChild,
  AfterViewChecked
} from '@angular/core';

import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Subscription, finalize } from 'rxjs';

import { ApiService } from '../../../service/api.service';
import { SacolaService } from '../../../service/sacola.service';


/**
 * Interface responsável por representar uma mensagem do chat.
 *
 * tipo: identifica quem enviou a mensagem.
 * texto: conteúdo da mensagem enviada ou recebida.
 */
interface ChatMensagem {
  tipo: 'usuario' | 'ia';
  texto: string;
}


/**
 * Componente responsável pelo assistente virtual da lanchonete.
 *
 * Responsabilidades:
 * - Gerenciar a abertura e fechamento do chat.
 * - Enviar mensagens para a API de inteligência artificial.
 * - Receber respostas progressivamente através de streaming.
 * - Atualizar a sacola após operações realizadas pela IA.
 * - Controlar a rolagem automática das mensagens.
 * - Permitir o cancelamento da geração.
 * - Redirecionar o cliente para a página da sacola.
 */
@Component({
  selector: 'app-chat',
  imports: [FormsModule],
  templateUrl: './chat.html',
  styleUrl: './chat.css'
})
export class Chat implements OnDestroy, AfterViewChecked {

  // ==================================================
  // REFERÊNCIAS E CONTROLE DE ROLAGEM
  // ==================================================

  /**
   * Referência ao elemento HTML que contém as mensagens.
   * Utilizada para controlar a rolagem vertical do chat.
   */
  @ViewChild('areaMensagens')
  private areaMensagens?: ElementRef<HTMLDivElement>;

  /**
   * Indica que a rolagem deverá ser atualizada
   * após a renderização do HTML.
   */
  private rolagemPendente = false;


  // ==================================================
  // SIGNALS E ESTADOS DO COMPONENTE
  // ==================================================

  // Controla se a janela do chat está aberta.
  readonly aberto = signal(false);

  // Indica que existe uma requisição em andamento.
  readonly carregando = signal(false);

  // Indica que a IA começou a transmitir a resposta.
  readonly escrevendo = signal(false);

  /**
   * Armazena o histórico de mensagens exibido no chat.
   * Inicialmente contém a mensagem de boas-vindas.
   */
  readonly mensagens = signal<ChatMensagem[]>([
    {
      tipo: 'ia',
      texto: 'Olá! 🍔 Sou o assistente virtual da lanchonete. Como posso ajudar você?'
    }
  ]);

  // Armazena o texto digitado pelo cliente.
  mensagem = '';

  /**
   * Armazena a inscrição da requisição de streaming.
   * Permite cancelar o recebimento da resposta.
   */
  private streaming?: Subscription;


  // ==================================================
  // INJEÇÃO DE DEPENDÊNCIAS
  // ==================================================

  constructor(

    // Responsável pela comunicação com o back-end.
    private apiService: ApiService,

    // Responsável pelo gerenciamento da sacola.
    // Público para permitir acesso pelo template HTML.
    public sacolaService: SacolaService,

    // Responsável pela navegação entre páginas.
    private router: Router

  ) { }


  // ==================================================
  // CONTROLE DA JANELA DO CHAT
  // ==================================================

  /**
   * Abre ou fecha a janela do assistente virtual.
   */
  alternarChat(): void {

    this.aberto.update(valor => !valor);

    // Ao abrir o chat, exibe as mensagens mais recentes.
    if (this.aberto()) {

      this.solicitarRolagem();
    }
  }


  // ==================================================
  // ENVIO DE MENSAGENS E STREAMING
  // ==================================================

  /**
   * Envia a mensagem do cliente para o agente de IA.
   *
   * A resposta é recebida em pequenos fragmentos
   * e adicionada progressivamente ao histórico.
   */
  enviarMensagem(): void {

    // Remove espaços desnecessários da mensagem.
    const texto = this.mensagem.trim();

    // Impede mensagens vazias e requisições simultâneas.
    if (!texto || this.carregando()) {
      return;
    }

    /**
     * Adiciona duas mensagens ao histórico:
     * 1. Mensagem enviada pelo cliente.
     * 2. Mensagem vazia que receberá a resposta da IA.
     */
    this.mensagens.update(lista => [
      ...lista,
      {
        tipo: 'usuario',
        texto
      },
      {
        tipo: 'ia',
        texto: ''
      }
    ]);

    // Identifica a posição da resposta da IA no histórico.
    const indiceResposta = this.mensagens().length - 1;

    // Limpa o campo de digitação.
    this.mensagem = '';

    // Atualiza os estados da interface.
    this.carregando.set(true);
    this.escrevendo.set(false);

    // Solicita rolagem após adicionar as mensagens.
    this.solicitarRolagem();

    // Registra o início da requisição para medir o tempo.
    const inicio = performance.now();

    // Controla a identificação do primeiro fragmento.
    let primeiroFragmento = true;

    /**
     * Inicia a comunicação com o endpoint de streaming.
     *
     * Envia a mensagem e o identificador da sacola
     * para que a IA possa executar as ferramentas Java.
     */
    this.streaming = this.apiService
      .enviarMensagemStream(
        texto,
        this.sacolaService.obterSacolaId()
      )
      .pipe(

        /**
         * Executado quando a requisição termina,
         * apresenta erro ou é cancelada.
         */
        finalize(() => {

          // Libera novamente o formulário.
          this.carregando.set(false);
          this.escrevendo.set(false);

          /**
           * Consulta a sacola no back-end.
           * Atualiza os produtos, quantidades e valores
           * após operações realizadas pela IA.
           */
          this.sacolaService.atualizarSacola();

          // Mantém a última mensagem visível.
          this.solicitarRolagem();

          // Registra o tempo total da requisição.
          console.log(
            'Tempo total do streaming:',
            ((performance.now() - inicio) / 1000)
              .toFixed(2),
            'segundos'
          );
        })
      )
      .subscribe({

        // ==============================================
        // RECEBIMENTO DOS FRAGMENTOS
        // ==============================================

        next: fragmento => {

          /**
           * Identifica quando a IA começa a responder.
           * Substitui o indicador de processamento
           * pelo cursor de escrita.
           */
          if (primeiroFragmento) {

            primeiroFragmento = false;

            this.escrevendo.set(true);

            // Registra o tempo até o primeiro fragmento.
            console.log(
              'Tempo até primeiro fragmento:',
              ((performance.now() - inicio) / 1000)
                .toFixed(2),
              'segundos'
            );
          }

          /**
           * Localiza a mensagem da IA e concatena
           * o novo fragmento ao conteúdo existente.
           */
          this.mensagens.update(lista =>
            lista.map((item, indice) => {

              if (indice !== indiceResposta) {
                return item;
              }

              return {
                ...item,
                texto: item.texto + fragmento
              };
            })
          );

          /**
           * Atualiza a rolagem a cada fragmento recebido.
           * Permite acompanhar a escrita da IA.
           */
          this.solicitarRolagem();
        },


        // ==============================================
        // TRATAMENTO DE ERROS
        // ==============================================

        error: erro => {

          console.error('Erro no streaming:', erro);

          /**
           * Preserva a resposta parcial, caso exista.
           * Caso contrário, apresenta uma mensagem de erro.
           */
          this.mensagens.update(lista =>
            lista.map((item, indice) => {

              if (indice !== indiceResposta) {
                return item;
              }

              return {
                ...item,
                texto: item.texto
                  ? item.texto +
                    '\n\n[Resposta interrompida]'
                  : 'Não foi possível obter a resposta. Verifique sua sacola antes de tentar novamente.'
              };
            })
          );

          // Exibe a mensagem de erro na área visível.
          this.solicitarRolagem();
        },


        // ==============================================
        // CONCLUSÃO DO STREAMING
        // ==============================================

        complete: () => {

          /**
           * Verifica se a IA retornou algum conteúdo.
           * Evita deixar uma mensagem vazia no histórico.
           */
          this.mensagens.update(lista =>
            lista.map((item, indice) =>
              indice === indiceResposta &&
              !item.texto.trim()
                ? {
                    ...item,
                    texto: 'O assistente não retornou uma resposta.'
                  }
                : item
            )
          );

          this.solicitarRolagem();

          console.log(
            'Streaming concluído com sucesso'
          );
        }
      });
  }


  // ==================================================
  // CANCELAMENTO DA GERAÇÃO
  // ==================================================

  /**
   * Interrompe o recebimento da resposta da IA.
   *
   * O cancelamento não desfaz operações que já foram
   * executadas no back-end, como adicionar produtos.
   */
  pararGeracao(): void {

    // Impede cancelamentos quando não existe uma geração.
    if (!this.carregando()) {
      return;
    }

    // Cancela a inscrição e interrompe o recebimento.
    this.streaming?.unsubscribe();

    this.streaming = undefined;

    // Informa ao cliente que a resposta foi interrompida.
    this.mensagens.update(lista =>
      lista.map((item, indice) =>
        indice === lista.length - 1 &&
        item.tipo === 'ia'
          ? {
              ...item,
              texto: item.texto +
                '\n\n[Geração interrompida]'
            }
          : item
      )
    );

    this.solicitarRolagem();
  }


  // ==================================================
  // NAVEGAÇÃO PARA A SACOLA
  // ==================================================

  /**
   * Fecha o chat e redireciona o cliente
   * para a página de finalização da compra.
   */
  irParaSacola(): void {

    // Impede a navegação durante uma operação da IA.
    if (this.carregando()) {
      return;
    }

    this.aberto.set(false);

    this.router.navigate(['/sacola']);
  }


  // ==================================================
  // CONTROLE DA ROLAGEM AUTOMÁTICA
  // ==================================================

  /**
   * Sinaliza que a rolagem precisa ser atualizada
   * após a próxima renderização do componente.
   */
  private solicitarRolagem(): void {

    this.rolagemPendente = true;
  }

  /**
   * Método do ciclo de vida do Angular.
   *
   * Executado após a verificação da visualização.
   * Permite atualizar a rolagem depois que as mensagens
   * foram renderizadas no HTML.
   */
  ngAfterViewChecked(): void {

    // Verifica se existe uma atualização pendente.
    if (!this.rolagemPendente || !this.areaMensagens) {
      return;
    }

    // Obtém o elemento HTML da área de mensagens.
    const elemento = this.areaMensagens.nativeElement;

    // Posiciona a rolagem no final do conteúdo.
    elemento.scrollTop = elemento.scrollHeight;

    // Finaliza a solicitação de rolagem.
    this.rolagemPendente = false;
  }


  // ==================================================
  // DESTRUIÇÃO DO COMPONENTE
  // ==================================================

  /**
   * Método do ciclo de vida do Angular.
   *
   * Executado quando o componente é destruído.
   * Cancela requisições pendentes para evitar
   * inscrições desnecessárias e vazamentos de memória.
   */
  ngOnDestroy(): void {

    this.streaming?.unsubscribe();

    this.streaming = undefined;
  }

}
