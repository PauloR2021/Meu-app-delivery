import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { LancheResponse } from '../models/Lanche.models';

import {
  ChatRequest,
  ChatResponse
} from '../models/Chat.models';

import {
  ItemAdicionarSacolaRequest,
  SacolaResponse,
  PedidoResponse,
  TipoEntrega,
  AlterarTipoEntregaRequest,
  FinalizarPedidoRequest
} from '../models/Sacola.models';

@Injectable({
  providedIn: 'root',
})
export class ApiService {

  private readonly apiUrl =
    'http://localhost:8080/api/lanches';

  private readonly apiUrlChat =
    'http://localhost:8080/api/agente/chat';

  private readonly apiUrlSacola =
    'http://localhost:8080/api/sacola';

  private readonly apiUrlChatStream =
    'http://localhost:8080/api/agente/chat/stream';

  constructor(private http: HttpClient) { }

  // GET - Listar todos os lanches
  listarLanches(): Observable<LancheResponse[]> {

    return this.http.get<LancheResponse[]>(
      this.apiUrl
    );
  }

  // GET - Buscar lanche por ID
  buscarLanchePorId(
    id: number
  ): Observable<LancheResponse> {

    return this.http.get<LancheResponse>(
      `${this.apiUrl}/${id}`
    );
  }

  // POST - Chat com a IA
  enviarMensagem(
    mensagem: string,
    sacolaId: string
  ): Observable<ChatResponse> {

    const request: ChatRequest = {
      mensagem,
      sacolaId
    };

    return this.http.post<ChatResponse>(
      this.apiUrlChat,
      request
    );
  }

  // GET - Consultar sacola
  consultarSacola(
    sacolaId: string
  ): Observable<SacolaResponse> {

    return this.http.get<SacolaResponse>(
      `${this.apiUrlSacola}/${sacolaId}`
    );
  }

  // POST - Adicionar produtos
  adicionarLanchesSacola(
    sacolaId: string,
    itens: ItemAdicionarSacolaRequest[]
  ): Observable<SacolaResponse> {

    return this.http.post<SacolaResponse>(
      `${this.apiUrlSacola}/${sacolaId}/adicionar`,
      itens
    );
  }

  // PATCH - Diminuir quantidade
  diminuirLancheSacola(
    sacolaId: string,
    lancheId: number
  ): Observable<SacolaResponse> {

    return this.http.patch<SacolaResponse>(
      `${this.apiUrlSacola}/${sacolaId}/diminuir/${lancheId}`,
      {}
    );
  }

  // PATCH - Alterar modalidade de entrega
  alterarTipoEntrega(
    sacolaId: string,
    tipoEntrega: TipoEntrega
  ): Observable<SacolaResponse> {

    const request: AlterarTipoEntregaRequest = {
      tipoEntrega
    };

    return this.http.patch<SacolaResponse>(
      `${this.apiUrlSacola}/${sacolaId}/tipo-entrega`,
      request
    );
  }

  // POST - Finalizar pedido
  finalizarPedido(
    sacolaId: string,
    enderecoEntrega: string | null
  ): Observable<PedidoResponse> {

    const request: FinalizarPedidoRequest = {
      enderecoEntrega
    };

    return this.http.post<PedidoResponse>(
      `${this.apiUrlSacola}/${sacolaId}/finalizar`,
      request
    );
  }


  enviarMensagemStream(
    mensagem: string,
    sacolaId: string
  ): Observable<string> {

    return new Observable<string>(subscriber => {

      const controller = new AbortController();

      const executar = async () => {

        let reader: ReadableStreamDefaultReader<Uint8Array>
          | undefined;

        try {

          const response = await fetch(
            this.apiUrlChatStream,
            {
              method: 'POST',
              headers: {
                'Content-Type': 'application/json',
                'Accept': 'text/event-stream'
              },
              body: JSON.stringify({
                mensagem,
                sacolaId
              }),
              signal: controller.signal
            }
          );

          if (!response.ok) {
            throw new Error(
              `Erro HTTP: ${response.status}`
            );
          }

          if (!response.body) {
            throw new Error(
              'A resposta não possui conteúdo'
            );
          }

          reader = response.body.getReader();

          const decoder = new TextDecoder('utf-8');

          let buffer = '';

          const processarEventos = () => {

            let separador = /\r?\n\r?\n/.exec(buffer);

            while (separador) {

              const evento = buffer.slice(
                0,
                separador.index
              );

              buffer = buffer.slice(
                separador.index + separador[0].length
              );

              const linhas = evento
                .split(/\r?\n/)
                .filter(linha =>
                  linha.startsWith('data:')
                )
                .map(linha => {

                  const conteudo = linha.slice(5);

                  return conteudo.startsWith(' ')
                    ? conteudo.slice(1)
                    : conteudo;
                });

              if (linhas.length > 0) {

                const fragmento = linhas.join('\n');

                subscriber.next(fragmento);
              }

              separador = /\r?\n\r?\n/.exec(buffer);
            }
          };

          while (!subscriber.closed) {

            const { done, value } = await reader.read();

            if (done) {
              buffer += decoder.decode();
              processarEventos();
              break;
            }

            buffer += decoder.decode(value, {
              stream: true
            });

            processarEventos();
          }

          subscriber.complete();

        } catch (erro) {

          if (!subscriber.closed) {
            subscriber.error(erro);
          }

        } finally {

          reader?.releaseLock();
        }
      };

      void executar();

      return () => {
        controller.abort();
      };
    });
  }

}
