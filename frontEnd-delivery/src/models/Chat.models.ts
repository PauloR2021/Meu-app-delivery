export interface ChatRequest{
  mensagem : string;
  sacolaId: string;
}

export interface ChatResponse{
  resposta : string;
}

export interface ChatMensagem{
  tipo: 'usuario' | 'ia';
  texto: string;
}
