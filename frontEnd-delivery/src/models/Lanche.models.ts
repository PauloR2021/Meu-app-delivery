export interface LancheResponse {
  id: number;
  nome: string;
  descricao : string;
  preco: number;
  imagemUrl:string | null;
  disponivel:boolean;

}
