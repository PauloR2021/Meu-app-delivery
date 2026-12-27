import { Component } from '@angular/core';
import { Header } from '../../components/header/header';
import { Main } from './components/main/main';
import { Footer } from '../../components/footer/footer';
import { Chat } from '../../components/chat/chat';
@Component({
  imports: [Header, Main, Footer, Chat],
  selector: 'app-home',
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home {}
