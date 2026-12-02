import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { ApiService, Atendimento, Cliente, Dashboard, Profissional } from './api.service';
import { AuthService } from './auth.service';

@Component({
  selector: 'app-root',
  imports: [FormsModule, DatePipe, DecimalPipe],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App implements OnInit {
  readonly auth = inject(AuthService);
  private readonly api = inject(ApiService);
  readonly view = signal<'dashboard' | 'clientes' | 'profissionais' | 'agenda'>('dashboard');
  readonly dashboard = signal<Dashboard | null>(null);
  readonly clientes = signal<Cliente[]>([]);
  readonly profissionais = signal<Profissional[]>([]);
  readonly profissionalEmEdicao = signal<number | null>(null);
  readonly salvandoProfissional = signal(false);
  readonly atendimentos = signal<Atendimento[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly login = { usuario: 'admin', senha: 'admin123' };
  cliente = { nome: '', email: '', telefone: '' };
  profissional = { nome: '', especialidade: '' };
  edicaoProfissional = { nome: '', especialidade: '', ativo: true };
  atendimento = { clienteId: 0, profissionalId: 0, dataHora: '', motivo: '', valor: 180 };

  ngOnInit(): void {
    this.atendimento.dataHora = this.dataFutura();
    if (this.auth.autenticado()) void this.carregar();
  }

  async entrar(): Promise<void> {
    this.auth.login(this.login.usuario, this.login.senha);
    await this.carregar();
  }

  sair(): void {
    this.auth.logout();
    this.error.set('');
  }

  async carregar(): Promise<void> {
    this.loading.set(true);
    this.error.set('');
    try {
      const [dashboard, clientes, profissionais, atendimentos] = await Promise.all([
        firstValueFrom(this.api.dashboard()), firstValueFrom(this.api.clientes()),
        firstValueFrom(this.api.profissionais()), firstValueFrom(this.api.atendimentos())
      ]);
      this.dashboard.set(dashboard);
      this.clientes.set(clientes);
      this.profissionais.set(profissionais);
      this.atendimentos.set(atendimentos);
      if (!this.atendimento.clienteId && clientes.length) this.atendimento.clienteId = clientes[0].id;
      if (!this.atendimento.profissionalId && profissionais.length) this.atendimento.profissionalId = profissionais[0].id;
    } catch {
      this.error.set('Não foi possível carregar os dados. Confira o login e se o backend está em execução.');
    } finally {
      this.loading.set(false);
    }
  }

  async salvarCliente(): Promise<void> {
    await this.executar(() => this.api.criarCliente(this.cliente));
    this.cliente = { nome: '', email: '', telefone: '' };
  }

  async salvarProfissional(): Promise<void> {
    await this.executar(() => this.api.criarProfissional(this.profissional));
    this.profissional = { nome: '', especialidade: '' };
  }

  iniciarEdicaoProfissional(item: Profissional): void {
    this.edicaoProfissional = { nome: item.nome, especialidade: item.especialidade, ativo: item.ativo };
    this.profissionalEmEdicao.set(item.id);
    this.error.set('');
  }

  cancelarEdicaoProfissional(): void {
    this.profissionalEmEdicao.set(null);
    this.edicaoProfissional = { nome: '', especialidade: '', ativo: true };
  }

  async salvarEdicaoProfissional(id: number): Promise<void> {
    this.salvandoProfissional.set(true);
    try {
      const sucesso = await this.executar(() => this.api.atualizarProfissional(id, { ...this.edicaoProfissional }));
      if (sucesso) this.cancelarEdicaoProfissional();
    } finally {
      this.salvandoProfissional.set(false);
    }
  }

  async salvarAtendimento(): Promise<void> {
    await this.executar(() => this.api.criarAtendimento({ ...this.atendimento, valor: Number(this.atendimento.valor) }));
    this.atendimento.motivo = '';
    this.atendimento.dataHora = this.dataFutura();
  }

  async alterarStatus(item: Atendimento, status: string): Promise<void> {
    await this.executar(() => this.api.alterarStatus(item.id, status));
  }

  private async executar(operacao: () => unknown): Promise<boolean> {
    this.error.set('');
    try {
      await firstValueFrom(operacao() as never);
      await this.carregar();
      return true;
    } catch (error: unknown) {
      const detail = (error as { error?: { detail?: string } })?.error?.detail;
      this.error.set(detail || 'Não foi possível concluir a operação. Revise os dados informados.');
      return false;
    }
  }

  private dataFutura(): string {
    const date = new Date(Date.now() + 7 * 86400000);
    date.setMinutes(date.getMinutes() - date.getTimezoneOffset(), 0, 0);
    return date.toISOString().slice(0, 16);
  }
}
