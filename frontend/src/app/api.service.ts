import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export interface Cliente { id: number; nome: string; email: string; telefone: string; }
export interface Profissional { id: number; nome: string; especialidade: string; ativo: boolean; }
export interface Atendimento {
  id: number; clienteNome: string; profissionalNome: string; dataHora: string;
  motivo: string; valor: number; status: 'AGENDADO' | 'CONCLUIDO' | 'CANCELADO';
}
export interface Dashboard {
  totalClientes: number; profissionaisAtivos: number; atendimentosAgendados: number;
  atendimentosConcluidos: number; receitaConcluida: number;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  dashboard() { return this.http.get<Dashboard>('/api/dashboard'); }
  clientes() { return this.http.get<Cliente[]>('/api/clientes'); }
  criarCliente(data: Omit<Cliente, 'id'>) { return this.http.post<Cliente>('/api/clientes', data); }
  profissionais() { return this.http.get<Profissional[]>('/api/profissionais'); }
  criarProfissional(data: { nome: string; especialidade: string }) { return this.http.post<Profissional>('/api/profissionais', data); }
  atualizarProfissional(id: number, data: Omit<Profissional, 'id'>) { return this.http.put<Profissional>(`/api/profissionais/${id}`, data); }
  atendimentos() { return this.http.get<Atendimento[]>('/api/atendimentos'); }
  criarAtendimento(data: unknown) { return this.http.post<Atendimento>('/api/atendimentos', data); }
  alterarStatus(id: number, status: string) { return this.http.patch<Atendimento>(`/api/atendimentos/${id}/status`, { status }); }
}
