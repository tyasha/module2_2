package controller;

/**
 * Общий контракт CRUD-контроллера: набор действий, одинаковый для всех сущностей.
 * Позволяет PowerBankView обходиться одним параметризованным меню вместо трёх дублей.
 */
public interface CrudController {
    void create();

    void findById();

    void findAll();

    void update();

    void delete();
}
