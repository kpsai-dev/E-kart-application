import { Category } from './category';

export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  stock: number;
  available: boolean;
  unit: string;
  category: Category;
}