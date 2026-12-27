
import { SacolaService } from '../../../../../service/sacola.service';
import { ApiService } from '../../../../../service/api.service';
import { Component, OnInit, signal } from '@angular/core';
import { LancheResponse } from '../../../../../models/Lanche.models';
import { CurrencyPipe } from '@angular/common';


@Component({
  imports: [CurrencyPipe],
  selector: 'app-main',
  styleUrl: './main.css',
  templateUrl: './main.html',
})
export class Main implements OnInit{

  lanches = signal<LancheResponse[]>([]);

  constructor(
    private apiService : ApiService,
    private sacolaService : SacolaService
  ) {}

  ngOnInit(): void {
    this.carregarLanches();
  }

  carregarLanches():void{
    this.apiService.listarLanches().subscribe({
      next: (response) =>{
        this.lanches.set(response);

        console.log('Resposta da API:', response);
        console.log('Quantidade:', this.lanches().length);
      },
      error:(erro) =>{
        console.error('Error ao buscar lanches:',erro)
      }
    });
  }

  adicionarLanche(lanche: LancheResponse): void{

  this.sacolaService.adicionar(
    lanche.nome,
    1
  );
  }

  diminuirLanche(id:number):void{
    this.sacolaService.diminuir(id);
  }

  quantidadeLanche(id: number){
    return this.sacolaService.quantidadeDoProduto(id);
  }


}
