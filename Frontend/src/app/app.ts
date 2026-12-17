import { Component, signal } from '@angular/core';
import {PersonasPage} from './pages/personas-page/personas-page.component';


@Component({
  selector: 'personas-page',
  imports: [PersonasPage],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly title = signal('Frontend');
}
